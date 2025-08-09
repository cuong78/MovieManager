package com.group5.movietheater.serviceimpl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import com.group5.movietheater.dto.response.LoyaltyResponse;
import com.group5.movietheater.dto.response.LoyaltyTierResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.dto.response.UserLoyaltyInfo;
import com.group5.movietheater.dto.response.LoyaltyAdjustmentResponse;
import com.group5.movietheater.dto.response.PointHistoryResponse;
import com.group5.movietheater.entity.CustomerLoyalty;
import com.group5.movietheater.entity.Loyalty;
import com.group5.movietheater.entity.LoyaltyTier;
import com.group5.movietheater.entity.User;
import com.group5.movietheater.entity.LoyaltyAdjustmentHistory;
import com.group5.movietheater.entity.PointHistory;
import com.group5.movietheater.repository.LoyaltyAdjustmentHistoryRepository;
import com.group5.movietheater.repository.LoyaltyTierRepository;
import com.group5.movietheater.repository.PointHistoryRepository;
import com.group5.movietheater.repository.UserRepository;
import com.group5.movietheater.repository.LoyaltyRepository;
import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.group5.movietheater.dto.request.LoyaltyPointsAdjustmentRequest;
import com.group5.movietheater.dto.request.UpdateTierRequest;

import com.group5.movietheater.enums.LoyaltyAdjustmentType;
import com.group5.movietheater.enums.LoyaltyProgramStatus;
import com.group5.movietheater.exception.exceptions.BadRequestException;
import com.group5.movietheater.exception.exceptions.ResourceNotFoundException;
import com.group5.movietheater.mapper.LoyaltyMapper;
import com.group5.movietheater.mapper.LoyaltyTierMapper;
import com.group5.movietheater.mapper.PointHistoryMapper;

import com.group5.movietheater.service.LoyaltyService;

@Service
public class LoyaltyServiceImpl implements LoyaltyService {

    // Constants
    private static final String DEFAULT_SORT_FIELD = "programName";
    private static final String MEMBER_ROLE_NAME = "MEMBER";
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 50;
    private static final int MAX_POINT_ADJUSTMENT = 10000;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private LoyaltyTierMapper loyaltyTierMapper;

    @Autowired
    private LoyaltyMapper mapper;

    @Autowired
    private LoyaltyTierRepository loyaltyTierRepository;

    @Autowired
    private LoyaltyRepository loyaltyRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LoyaltyAdjustmentHistoryRepository loyaltyAdjustmentHistoryRepository;

    @Autowired
    private PointHistoryRepository pointHistoryRepository;

    @Override
    public ResponseObject getLoyaltyInfoByUserId(Long userId) {
        User user = createOrRetrieveLoyaltyData(userId);

        LoyaltyTier tier = user.getCustomerLoyalty().getCurrentTier();
        UserLoyaltyInfo loyaltyInfo = mapper.mapToUserLoyaltyInfo(user, tier);

        return ResponseObject.builder()
                .statusCode(HttpStatus.OK.value())
                .message("Loyalty information retrieved successfully")
                .data(loyaltyInfo)
                .build();
    }

    /**
     * Creates or retrieves loyalty data for a user.
     * @param userId The ID of the user to create or retrieve loyalty data for
     * @return The user with loyalty data
     */
    @Transactional
    public User createOrRetrieveLoyaltyData(Long userId) {
        User user = userRepo.findWithCustomerLoyaltyById(userId).orElseGet(() -> {
            // If user doesn't have loyalty information, create default loyalty data
            User foundUser =
                    userRepo.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));

            // Find the lowest tier (tier with lowest threshold points)
            LoyaltyTier lowestTier = loyaltyTierRepository.findAll().stream()
                    .min(Comparator.comparingInt(LoyaltyTier::getThresholdPoints))
                    .orElseThrow(() -> new ResourceNotFoundException("No loyalty tiers found"));

            // Create new CustomerLoyalty with 0 points
            CustomerLoyalty loyalty = CustomerLoyalty.builder()
                    .user(foundUser)
                    .loyaltyPoints(0)
                    .currentPoints(0)
                    .currentTier(lowestTier)
                    .build();

            foundUser.setCustomerLoyalty(loyalty);
            return userRepo.save(foundUser);
        });

        return user;
    }

    @Override
    @Transactional
    public ResponseObject getLoyaltyInfoByAuthUser(Authentication authentication) {
        User authenticatedUser = (User) authentication.getPrincipal();
        Long userId = authenticatedUser.getUserId();

        User user = createOrRetrieveLoyaltyData(userId);

        UserLoyaltyInfo loyaltyInfo =
                mapper.mapToUserLoyaltyInfo(user, user.getCustomerLoyalty().getCurrentTier());

        return buildSuccessResponse("Your loyalty information retrieved successfully", loyaltyInfo);
    }

    @Override
    public ResponseObject getAllLoyaltyPrograms(int page, int size) {
        Page<Loyalty> programPage = loyaltyRepository.findAll(createPageRequest(page, size));
        if (programPage.isEmpty()) {
            return ResponseObject.builder()
                    .statusCode(HttpStatus.NO_CONTENT.value())
                    .message("No loyalty programs found")
                    .data(null)
                    .build();
        }

        List<LoyaltyResponse> dtos = programPage.getContent().stream()
                .map(mapper::mapToLoyaltyResponse)
                .collect(Collectors.toList());

        Map<String, Object> res = new HashMap<>();
        res.put("content", dtos);
        res.put("currentPage", programPage.getNumber());
        res.put("totalItems", programPage.getTotalElements());
        res.put("totalPages", programPage.getTotalPages());
        res.put("pageSize", programPage.getSize());

        return ResponseObject.builder()
                .statusCode(HttpStatus.OK.value())
                .message("All loyalty programs retrieved successfully")
                .data(res)
                .build();
    }

    @Override
    public ResponseObject getAvailableLoyaltyPrograms(int page, int size) {
        Page<Loyalty> available = loyaltyRepository.findByStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                LoyaltyProgramStatus.ACTIVE, LocalDate.now(), LocalDate.now(), createPageRequest(page, size));
        if (available.isEmpty()) {
            return ResponseObject.builder()
                    .statusCode(HttpStatus.NO_CONTENT.value())
                    .message("No available loyalty programs found")
                    .data(null)
                    .build();
        }

        List<LoyaltyResponse> dtos = available.getContent().stream()
                .map(mapper::mapToLoyaltyResponse)
                .collect(Collectors.toList());

        Map<String, Object> res = new HashMap<>();
        res.put("content", dtos);
        res.put("currentPage", available.getNumber());
        res.put("totalItems", available.getTotalElements());
        res.put("totalPages", available.getTotalPages());
        res.put("pageSize", available.getSize());

        return ResponseObject.builder()
                .statusCode(HttpStatus.OK.value())
                .message("Available loyalty programs retrieved successfully")
                .data(res)
                .build();
    }

    @Override
    public ResponseObject getTiersByLoyaltyId(Long loyaltyId) {
        Loyalty loyalty = loyaltyRepository
                .findById(loyaltyId)
                .orElseThrow(() -> new ResourceNotFoundException("Loyalty program not found with id: " + loyaltyId));

        List<LoyaltyTierResponse> tierResponses = loyalty.getTiers().stream()
                .sorted(Comparator.comparingInt(LoyaltyTier::getThresholdPoints))
                .map(loyaltyTierMapper::mapToDto)
                .toList();

        return ResponseObject.builder()
                .statusCode(HttpStatus.OK.value())
                .message("Tiers retrieved successfully")
                .data(tierResponses)
                .build();
    }

    @Override
    public ResponseObject updateTierDiscount(Long tierId, UpdateTierRequest request) {
        LoyaltyTier tier = loyaltyTierRepository
                .findById(tierId)
                .orElseThrow(() -> new ResourceNotFoundException("Tier not found with id: " + tierId));

        if (request.getEffectiveFrom() == null || !request.getEffectiveFrom().isAfter(LocalDate.now())) {
            if (request.getDiscountPercentage() != null) {
                tier.setDiscountPercentage(request.getDiscountPercentage());
            }

            // Fix: Use StringUtils.hasText instead of inefficient empty string check
            if (StringUtils.hasText(request.getTierName())) {
                tier.setTierName(request.getTierName().trim());
            }

            if (request.getThresholdPoints() != null) {
                tier.setThresholdPoints(request.getThresholdPoints());
            }
        } else {
            throw new BadRequestException("Scheduled updates not yet supported");
        }

        loyaltyTierRepository.save(tier);
        LoyaltyTierResponse responseDto = loyaltyTierMapper.mapToDto(tier);

        return ResponseObject.builder()
                .statusCode(HttpStatus.OK.value())
                .message("Tier updated successfully")
                .data(responseDto)
                .build();
    }

    @Override
    public ResponseObject getTierById(Long tierId) {
        LoyaltyTier tier = loyaltyTierRepository
                .findById(tierId)
                .orElseThrow(() -> new ResourceNotFoundException("Tier not found with id: " + tierId));

        LoyaltyTierResponse responseDto = loyaltyTierMapper.mapToDto(tier);

        return ResponseObject.builder()
                .statusCode(HttpStatus.OK.value())
                .message("Tier retrieved successfully")
                .data(responseDto)
                .build();
    }

    @Override
    @Transactional
    public ResponseObject adjustLoyaltyPoints(
            Long userId, LoyaltyPointsAdjustmentRequest request, Authentication authentication) {
        if (request == null || authentication == null) {
            throw new BadRequestException("Invalid request or authentication");
        }

        // Validate point amount
        if (request.getPointAmount() <= 0) {
            throw new BadRequestException("Point amount must be positive");
        }
        if (request.getPointAmount() > MAX_POINT_ADJUSTMENT) {
            throw new BadRequestException("Point adjustment cannot exceed " + MAX_POINT_ADJUSTMENT);
        }

        // Validate reason using StringUtils.hasText for better efficiency
        if (!StringUtils.hasText(request.getReason())) {
            throw new BadRequestException("Reason is required");
        }

        // Find customer by ID from path
        User customer = userRepository
                .findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + userId));

        if (customer.getCustomerLoyalty() == null) {
            throw new BadRequestException("Customer has no loyalty account");
        }

        CustomerLoyalty loyalty = customer.getCustomerLoyalty();
        Integer currentPoints = loyalty.getCurrentPoints() != null ? loyalty.getCurrentPoints() : 0;
        int newPoints = currentPoints;

        // Calculate new points
        if (request.getAdjustmentType() == LoyaltyAdjustmentType.ADD) {
            newPoints += request.getPointAmount();
        } else {
            if (currentPoints < request.getPointAmount()) {
                throw new BadRequestException("Can't reduce points below 0");
            }
            newPoints -= request.getPointAmount();
        }

        // Update points
        loyalty.setCurrentPoints(newPoints);
        Integer loyaltyPoints = loyalty.getLoyaltyPoints() != null ? loyalty.getLoyaltyPoints() : 0;
        loyalty.setLoyaltyPoints(loyaltyPoints
                + (request.getAdjustmentType() == LoyaltyAdjustmentType.ADD
                ? request.getPointAmount()
                : -request.getPointAmount()));

        // Update tier if needed
        updateLoyaltyTier(loyalty);

        // Save adjustment history
        User admin = (User) authentication.getPrincipal();
        LoyaltyAdjustmentHistory history = LoyaltyAdjustmentHistory.builder()
                .customerLoyalty(loyalty)
                .adjustmentType(request.getAdjustmentType())
                .amount(request.getPointAmount())
                .reason(request.getReason())
                .admin(admin)
                .previousPoints(currentPoints)
                .newPoints(newPoints)
                .build();

        loyaltyAdjustmentHistoryRepository.save(history);

        PointHistory pointHistory = PointHistory.builder()
                .type(request.getAdjustmentType().name()) // "ADD" or "DEDUCT"
                .amount(request.getPointAmount())
                .dateTime(LocalDateTime.now())
                .user(customer)
                .build();

        pointHistoryRepository.save(pointHistory);

        // Build response
        LoyaltyAdjustmentResponse response = LoyaltyAdjustmentResponse.builder()
                .customerId(customer.getUserId())
                .customerName(customer.getFullName())
                .customerEmail(customer.getEmail())
                .previousPoints(currentPoints)
                .newPoints(newPoints)
                .adjustmentType(request.getAdjustmentType().name())
                .adjustedAmount(request.getPointAmount())
                .reason(request.getReason())
                .adjustedBy(admin.getFullName())
                .adjustmentDate(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME))
                .build();

        return ResponseObject.builder()
                .statusCode(HttpStatus.OK.value())
                .message("Loyalty points adjusted successfully")
                .data(response)
                .build();
    }

    private PageRequest createPageRequest(int page, int size) {
        int validatedPage = Math.max(page, 0);
        int validatedSize = size <= 0 ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);
        return PageRequest.of(
                validatedPage, validatedSize, Sort.by(DEFAULT_SORT_FIELD).ascending());
    }

    private void validateUserLoyaltyInfo(User user) {
        // If user has no loyalty information, create it
        if (user.getCustomerLoyalty() == null) {
            User updatedUser = createOrRetrieveLoyaltyData(user.getUserId());
            user.setCustomerLoyalty(updatedUser.getCustomerLoyalty());
        }
        // If user has no tier assigned, update with the lowest tier
        if (user.getCustomerLoyalty().getCurrentTier() == null) {
            LoyaltyTier lowestTier = loyaltyTierRepository.findAll().stream()
                    .min(Comparator.comparingInt(LoyaltyTier::getThresholdPoints))
                    .orElseThrow(() -> new ResourceNotFoundException("No loyalty tiers found"));
            user.getCustomerLoyalty().setCurrentTier(lowestTier);
            userRepo.save(user);
        }
    }

    private ResponseObject buildSuccessResponse(String message, Object data) {
        return ResponseObject.builder()
                .statusCode(HttpStatus.OK.value())
                .message(message)
                .data(data)
                .build();
    }

    private void updateLoyaltyTier(CustomerLoyalty loyalty) {
        if (loyalty == null || loyalty.getCurrentPoints() == null) {
            return;
        }

        // Modified to use List instead of Optional to handle duplicates
        List<LoyaltyTier> tiers = loyaltyTierRepository.findByThresholdPointsLessThanEqualOrderByThresholdPointsDesc(
                loyalty.getCurrentPoints());

        if (!tiers.isEmpty()) {
            // Get the tier with highest threshold points (first in the list)
            LoyaltyTier newTier = tiers.get(0);

            if (loyalty.getCurrentTier() == null
                    || !loyalty.getCurrentTier().getId().equals(newTier.getId())) {
                loyalty.setCurrentTier(newTier);
            }
        }
    }

    @Override
    public ResponseObject searchCustomerById(Long userId) {
        if (userId == null) {
            throw new BadRequestException("User ID cannot be null");
        }

        User customer = userRepository
                .findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + userId));

        // Fix: Position literal first in comparison
        boolean isMember = customer.getRoles().stream()
                .anyMatch(role -> MEMBER_ROLE_NAME.equalsIgnoreCase(role.getName()));

        if (customer.getCustomerLoyalty() == null) {
            if (isMember) {
                customer = createOrRetrieveLoyaltyData(customer.getUserId());
            } else {
                throw new BadRequestException("User is not a member and has no loyalty account");
            }
        }

        return buildLoyaltySearchResponse(customer);
    }

    @Override
    public ResponseObject searchCustomerByEmail(String email) {
        // Use StringUtils.hasText for efficient string validation
        if (!StringUtils.hasText(email)) {
            throw new BadRequestException("Email cannot be null or empty");
        }

        User customer = userRepository
                .findWithCustomerLoyaltyByEmail(email.trim().toLowerCase(Locale.ROOT))
                .map(user -> {
                    if (user.getCustomerLoyalty() == null) {
                        return createOrRetrieveLoyaltyData(user.getUserId());
                    }
                    return user;
                })
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with email: " + email));

        return buildLoyaltySearchResponse(customer);
    }

    @Override
    public ResponseObject searchCustomerByPhone(String phone) {
        // Use StringUtils.hasText for efficient string validation
        if (!StringUtils.hasText(phone)) {
            throw new BadRequestException("Phone number cannot be null or empty");
        }

        User customer = userRepository
                .findWithCustomerLoyaltyByPhone(phone.trim())
                .map(user -> {
                    if (user.getCustomerLoyalty() == null) {
                        return createOrRetrieveLoyaltyData(user.getUserId());
                    }
                    return user;
                })
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with phone: " + phone));

        return buildLoyaltySearchResponse(customer);
    }

    private ResponseObject buildLoyaltySearchResponse(User customer) {
        // If customer has no loyalty information, create it
        User finalCustomer = customer;
        if (customer.getCustomerLoyalty() == null) {
            finalCustomer = createOrRetrieveLoyaltyData(customer.getUserId());
        }

        LoyaltyTier tier = finalCustomer.getCustomerLoyalty().getCurrentTier();
        // If customer has no tier assigned, validate and update
        if (tier == null) {
            validateUserLoyaltyInfo(finalCustomer);
            tier = finalCustomer.getCustomerLoyalty().getCurrentTier();
        }

        UserLoyaltyInfo loyaltyInfo = mapper.mapToUserLoyaltyInfo(finalCustomer, tier);

        return ResponseObject.builder()
                .statusCode(HttpStatus.OK.value())
                .message("Customer loyalty information retrieved successfully")
                .data(loyaltyInfo)
                .build();
    }

    @Override
    public ResponseObject getPointHistoryForAuthUser(Authentication authentication, int page, int size) {
        User user = (User) authentication.getPrincipal();
        return getPointHistory(user.getUserId(), page, size);
    }

    @Override
    public ResponseObject getPointHistoryForUser(Long userId, int page, int size) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        }
        return getPointHistory(userId, page, size);
    }

    private ResponseObject getPointHistory(Long userId, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("dateTime").descending());
        Page<PointHistory> historyPage = pointHistoryRepository.findByUserUserId(userId, pageable);

        if (historyPage.isEmpty()) {
            return ResponseObject.builder()
                    .statusCode(HttpStatus.NO_CONTENT.value())
                    .message("No point history found")
                    .data(null)
                    .build();
        }

        // Map to DTO
        Page<PointHistoryResponse> dtoPage = historyPage.map(PointHistoryMapper.INSTANCE::toDto);

        Map<String, Object> response = new HashMap<>();
        response.put("content", dtoPage.getContent());
        response.put("currentPage", dtoPage.getNumber());
        response.put("totalItems", dtoPage.getTotalElements());
        response.put("totalPages", dtoPage.getTotalPages());

        return ResponseObject.builder()
                .statusCode(HttpStatus.OK.value())
                .message("Point history retrieved successfully")
                .data(response)
                .build();
    }
}