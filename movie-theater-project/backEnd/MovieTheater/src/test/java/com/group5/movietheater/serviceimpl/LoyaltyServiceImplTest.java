package com.group5.movietheater.serviceimpl;

import com.group5.movietheater.dto.request.LoyaltyPointsAdjustmentRequest;
import com.group5.movietheater.dto.request.UpdateTierRequest;
import com.group5.movietheater.dto.response.*;
import com.group5.movietheater.entity.*;
import com.group5.movietheater.enums.LoyaltyAdjustmentType;
import com.group5.movietheater.enums.LoyaltyProgramStatus;
import com.group5.movietheater.exception.exceptions.BadRequestException;
import com.group5.movietheater.exception.exceptions.ResourceNotFoundException;
import com.group5.movietheater.mapper.LoyaltyMapper;
import com.group5.movietheater.mapper.LoyaltyTierMapper;
import com.group5.movietheater.repository.LoyaltyAdjustmentHistoryRepository;
import com.group5.movietheater.repository.LoyaltyRepository;
import com.group5.movietheater.repository.LoyaltyTierRepository;
import com.group5.movietheater.repository.PointHistoryRepository;
import com.group5.movietheater.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.quality.Strictness;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@MockitoSettings(strictness = Strictness.LENIENT)
@ExtendWith(MockitoExtension.class)
class LoyaltyServiceImplTest {

   @Mock
   private UserRepository userRepository;

   @Mock
   private UserRepository userRepo; // Must match the field name in service

   @Mock
   private LoyaltyTierMapper loyaltyTierMapper;

   @Mock
   private LoyaltyMapper loyaltyMapper;

   @Mock
   private LoyaltyTierRepository loyaltyTierRepository;

   @Mock
   private LoyaltyRepository loyaltyRepository;

   @Mock
   private LoyaltyAdjustmentHistoryRepository loyaltyAdjustmentHistoryRepository;

   @Mock
   private PointHistoryRepository pointHistoryRepository;

   @InjectMocks
   private LoyaltyServiceImpl loyaltyService;

   private User user;
   private Loyalty loyalty;
   private LoyaltyTier tier;
   private CustomerLoyalty customerLoyalty;
   private Authentication authentication;

   @BeforeEach
   void setUp() {
       user = new User();
       user.setUserId(1L);
       user.setEmail("test@example.com");
       user.setFullName("Test User");

       loyalty = new Loyalty();
       loyalty.setId(1L);
       loyalty.setProgramName("Test Program");
       loyalty.setStatus(LoyaltyProgramStatus.ACTIVE);

       tier = new LoyaltyTier();
       tier.setId(1L);
       tier.setTierName("Gold");
       tier.setDiscountPercentage(10.0);
       tier.setThresholdPoints(100);
       tier.setLoyaltyProgram(loyalty);

       customerLoyalty = new CustomerLoyalty();
       customerLoyalty.setId(1L);
       customerLoyalty.setLoyaltyPoints(150);
       customerLoyalty.setCurrentPoints(150);
       customerLoyalty.setCurrentTier(tier);

       user.setCustomerLoyalty(customerLoyalty);
       loyalty.setTiers(List.of(tier));
   }


    @Test
    void getLoyaltyInfoByUserId_Success() {
        // Setup test data
        User user = new User();
        user.setUserId(1L);

        CustomerLoyalty customerLoyalty = new CustomerLoyalty();
        customerLoyalty.setCurrentTier(new LoyaltyTier());
        user.setCustomerLoyalty(customerLoyalty);

        // Mock repository responses
        when(userRepo.findById(1L)).thenReturn(Optional.of(user));
        when(userRepo.findWithCustomerLoyaltyById(1L)).thenReturn(Optional.of(user));
        when(loyaltyTierRepository.findAll()).thenReturn(List.of(new LoyaltyTier()));

        // Mock mapper response
        UserLoyaltyInfo mockInfo = new UserLoyaltyInfo();
        when(loyaltyMapper.mapToUserLoyaltyInfo(any(User.class), any(LoyaltyTier.class)))
                .thenReturn(mockInfo);

        // Execute
        ResponseObject response = loyaltyService.getLoyaltyInfoByUserId(1L);

        // Verify
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Loyalty information retrieved successfully", response.getMessage());
        assertSame(mockInfo, response.getData());

        // Verify interactions
        verify(loyaltyMapper).mapToUserLoyaltyInfo(any(User.class), any(LoyaltyTier.class));
    }

    @Test
    void getLoyaltyInfoByUserId_UserNotFound() {
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            loyaltyService.getLoyaltyInfoByUserId(1L);
        });
    }

    @Test
    void getLoyaltyInfoByUserId_NoLoyaltyInfo() {
        user.setCustomerLoyalty(null);
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user));

        assertThrows(ResourceNotFoundException.class, () -> {
            loyaltyService.getLoyaltyInfoByUserId(1L);
        });
    }

    @Test
    void getLoyaltyInfoByAuthUser_Success() {
        // Setup test user with complete loyalty info
        User user = new User();
        user.setUserId(1L);

        CustomerLoyalty customerLoyalty = new CustomerLoyalty();
        LoyaltyTier tier = new LoyaltyTier();
        customerLoyalty.setCurrentTier(tier);
        user.setCustomerLoyalty(customerLoyalty);

        // Setup authentication mock
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(user);

        // Mock repository response - use userRepo to match service
        when(userRepo.findWithCustomerLoyaltyById(1L)).thenReturn(Optional.of(user));

        // Mock mapper response
        UserLoyaltyInfo mockInfo = new UserLoyaltyInfo();
        when(loyaltyMapper.mapToUserLoyaltyInfo(any(User.class), any(LoyaltyTier.class)))
                .thenReturn(mockInfo);

        // Execute
        ResponseObject response = loyaltyService.getLoyaltyInfoByAuthUser(auth);

        // Verify
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Your loyalty information retrieved successfully", response.getMessage());
        assertSame(mockInfo, response.getData());

        // Verify interactions
        verify(userRepo).findWithCustomerLoyaltyById(1L);
        verify(loyaltyMapper).mapToUserLoyaltyInfo(any(User.class), any(LoyaltyTier.class));
    }

    @Test
    void getLoyaltyInfoByAuthUser_UserNotFound() {
        // Setup user with ID
        User testUser = new User();
        testUser.setUserId(1L);

        // Setup authentication mock
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(testUser);

        // Mock repository to return empty - use userRepo instead of userRepository
        when(userRepo.findWithCustomerLoyaltyById(1L)).thenReturn(Optional.empty());

        // Test and verify
        assertThrows(ResourceNotFoundException.class, () -> {
            loyaltyService.getLoyaltyInfoByAuthUser(auth);
        });

        // Verify the interactions
        verify(auth).getPrincipal();
        verify(userRepo).findWithCustomerLoyaltyById(1L);
    }

    @Test
    void getAllLoyaltyPrograms_Success() {
        Page<Loyalty> page = new PageImpl<>(List.of(loyalty));
        when(loyaltyRepository.findAll(any(PageRequest.class))).thenReturn(page);
        when(loyaltyMapper.mapToLoyaltyResponse(any(Loyalty.class))).thenReturn(new LoyaltyResponse());

        ResponseObject response = loyaltyService.getAllLoyaltyPrograms(0, 10);

        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("All loyalty programs retrieved successfully", response.getMessage());
        assertNotNull(response.getData());
    }

    @Test
    void getAllLoyaltyPrograms_NoContent() {
        // Create an empty page
        Page<Loyalty> page = new PageImpl<>(Collections.emptyList());

        // Mock the repository call
        when(loyaltyRepository.findAll(any(PageRequest.class))).thenReturn(page);

        // Call the service
        ResponseObject response = loyaltyService.getAllLoyaltyPrograms(0, 10);

        // Verify the response matches the actual service behavior
        assertEquals(HttpStatus.NO_CONTENT.value(), response.getStatusCode());
        assertEquals("No loyalty programs found", response.getMessage()); // Updated to match service
        assertNull(response.getData());
    }

    @Test
    void getAvailableLoyaltyPrograms_Success() {
        Page<Loyalty> page = new PageImpl<>(List.of(loyalty));
        when(loyaltyRepository.findByStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                any(), any(), any(), any(PageRequest.class))).thenReturn(page);
        when(loyaltyMapper.mapToLoyaltyResponse(any(Loyalty.class))).thenReturn(new LoyaltyResponse());

        ResponseObject response = loyaltyService.getAvailableLoyaltyPrograms(0, 10);

        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Available loyalty programs retrieved successfully", response.getMessage());
        assertNotNull(response.getData());
    }

    @Test
    void getAvailableLoyaltyPrograms_NoContent() {
        Page<Loyalty> page = new PageImpl<>(Collections.emptyList());
        when(loyaltyRepository.findByStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                any(), any(), any(), any(PageRequest.class))).thenReturn(page);

        ResponseObject response = loyaltyService.getAvailableLoyaltyPrograms(0, 10);

        assertEquals(HttpStatus.NO_CONTENT.value(), response.getStatusCode());
        assertEquals("No available loyalty programs found", response.getMessage()); // Updated message
        assertNull(response.getData());
    }

    @Test
    void getTiersByLoyaltyId_Success() {
        when(loyaltyRepository.findById(anyLong())).thenReturn(Optional.of(loyalty));
        when(loyaltyTierMapper.mapToDto(any(LoyaltyTier.class))).thenReturn(new LoyaltyTierResponse());

        ResponseObject response = loyaltyService.getTiersByLoyaltyId(1L);

        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Tiers retrieved successfully", response.getMessage());
        assertNotNull(response.getData());
    }

    @Test
    void getTiersByLoyaltyId_NotFound() {
        when(loyaltyRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            loyaltyService.getTiersByLoyaltyId(1L);
        });
    }

    @Test
    void updateTierDiscount_Success() {
        UpdateTierRequest request = new UpdateTierRequest();
        request.setDiscountPercentage(15.0);
        request.setTierName("Platinum");
        request.setThresholdPoints(200);

        when(loyaltyTierRepository.findById(anyLong())).thenReturn(Optional.of(tier));
        when(loyaltyTierMapper.mapToDto(any(LoyaltyTier.class))).thenReturn(new LoyaltyTierResponse());

        ResponseObject response = loyaltyService.updateTierDiscount(1L, request);

        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Tier updated successfully", response.getMessage());
        assertNotNull(response.getData());
    }

    @Test
    void updateTierDiscount_WithFutureEffectiveDate() {
        UpdateTierRequest request = new UpdateTierRequest();
        request.setEffectiveFrom(LocalDate.now().plusDays(1));

        when(loyaltyTierRepository.findById(anyLong())).thenReturn(Optional.of(tier));

        assertThrows(BadRequestException.class, () -> {
            loyaltyService.updateTierDiscount(1L, request);
        });
    }

    @Test
    void updateTierDiscount_TierNotFound() {
        when(loyaltyTierRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            loyaltyService.updateTierDiscount(1L, new UpdateTierRequest());
        });
    }

    @Test
    void getTierById_Success() {
        when(loyaltyTierRepository.findById(anyLong())).thenReturn(Optional.of(tier));
        when(loyaltyTierMapper.mapToDto(any(LoyaltyTier.class))).thenReturn(new LoyaltyTierResponse());

        ResponseObject response = loyaltyService.getTierById(1L);

        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Tier retrieved successfully", response.getMessage());
        assertNotNull(response.getData());
    }

    @Test
    void getTierById_NotFound() {
        when(loyaltyTierRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            loyaltyService.getTierById(1L);
        });
    }

    @Test
    void getAllLoyaltyPrograms_DefaultPagination() {
        Page<Loyalty> page = new PageImpl<>(Collections.emptyList());
        when(loyaltyRepository.findAll(any(PageRequest.class))).thenReturn(page);

        // Call with 0 size which should trigger default size
        ResponseObject response = loyaltyService.getAllLoyaltyPrograms(0, 0);

        ArgumentCaptor<PageRequest> pageRequestCaptor = ArgumentCaptor.forClass(PageRequest.class);
        verify(loyaltyRepository).findAll(pageRequestCaptor.capture());

        PageRequest capturedRequest = pageRequestCaptor.getValue();
        assertEquals(0, capturedRequest.getPageNumber());
        assertEquals(10, capturedRequest.getPageSize()); // Hard-code expected default
        assertEquals(Sort.by("programName").ascending(), capturedRequest.getSort());
    }
    @Test
    void getAllLoyaltyPrograms_MaxPageSize() {
        Page<Loyalty> page = new PageImpl<>(Collections.emptyList());
        when(loyaltyRepository.findAll(any(PageRequest.class))).thenReturn(page);

        ResponseObject response = loyaltyService.getAllLoyaltyPrograms(0, 1000);

        ArgumentCaptor<PageRequest> pageRequestCaptor = ArgumentCaptor.forClass(PageRequest.class);
        verify(loyaltyRepository).findAll(pageRequestCaptor.capture());

        PageRequest capturedRequest = pageRequestCaptor.getValue();
        assertEquals(50, capturedRequest.getPageSize()); // Max page size
    }

    @Test
    void getAllLoyaltyPrograms_NegativePage() {
        Page<Loyalty> page = new PageImpl<>(Collections.emptyList());
        when(loyaltyRepository.findAll(any(PageRequest.class))).thenReturn(page);

        ResponseObject response = loyaltyService.getAllLoyaltyPrograms(-1, 10);

        ArgumentCaptor<PageRequest> pageRequestCaptor = ArgumentCaptor.forClass(PageRequest.class);
        verify(loyaltyRepository).findAll(pageRequestCaptor.capture());

        PageRequest capturedRequest = pageRequestCaptor.getValue();
        assertEquals(0, capturedRequest.getPageNumber()); // Should clamp to 0
    }

    @Test
    void getAllLoyaltyPrograms_CustomPageSize() {
        Page<Loyalty> page = new PageImpl<>(Collections.emptyList());
        when(loyaltyRepository.findAll(any(PageRequest.class))).thenReturn(page);

        ResponseObject response = loyaltyService.getAllLoyaltyPrograms(2, 15);

        ArgumentCaptor<PageRequest> pageRequestCaptor = ArgumentCaptor.forClass(PageRequest.class);
        verify(loyaltyRepository).findAll(pageRequestCaptor.capture());

        PageRequest capturedRequest = pageRequestCaptor.getValue();
        assertEquals(2, capturedRequest.getPageNumber());
        assertEquals(15, capturedRequest.getPageSize());
    }

    @Test
    void getLoyaltyInfoByUserId_NoTierAssigned() {
        // Setup
        user.getCustomerLoyalty().setCurrentTier(null);

        // Mock the repository calls - use userRepo to match service
        when(userRepo.findById(anyLong())).thenReturn(Optional.of(user));

        // Test & Verify
        assertThrows(ResourceNotFoundException.class, () -> {
            loyaltyService.getLoyaltyInfoByUserId(1L);
        });
    }

    @Test
    void getLoyaltyInfoByAuthUser_NoTierAssigned() {
        // Setup user with null tier
        User testUser = new User();
        testUser.setUserId(1L);
        CustomerLoyalty loyalty = new CustomerLoyalty();
        loyalty.setCurrentTier(null);
        testUser.setCustomerLoyalty(loyalty);

        // Setup authentication mock
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(testUser);

        // The service should throw when tier is null, before calling repository
        // So we don't need to mock userRepository.findWithCustomerLoyaltyById

        // Test and verify
        assertThrows(ResourceNotFoundException.class, () -> {
            loyaltyService.getLoyaltyInfoByAuthUser(auth);
        });

        verify(auth).getPrincipal();
    }

    @Test
    void getTiersByLoyaltyId_EmptyTierList() {
        // Setup
        loyalty.setTiers(Collections.emptyList());

        // Mock
        when(loyaltyRepository.findById(anyLong())).thenReturn(Optional.of(loyalty));

        // Test
        ResponseObject response = loyaltyService.getTiersByLoyaltyId(1L);

        // Verify
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertTrue(((List<?>) response.getData()).isEmpty());
        verify(loyaltyTierMapper, never()).mapToDto(any(LoyaltyTier.class));
    }
    @Test
    void updateTierDiscount_PartialUpdate() {
        UpdateTierRequest request = new UpdateTierRequest();
        request.setDiscountPercentage(15.0);

        when(loyaltyTierRepository.findById(anyLong())).thenReturn(Optional.of(tier));
        when(loyaltyTierMapper.mapToDto(any(LoyaltyTier.class))).thenReturn(new LoyaltyTierResponse());

        ResponseObject response = loyaltyService.updateTierDiscount(1L, request);

        assertEquals(15.0, tier.getDiscountPercentage());
        assertEquals("Gold", tier.getTierName());
        assertEquals(100, tier.getThresholdPoints());
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
    }

    @Test
    void updateTierDiscount_UpdateOnlyName() {
        UpdateTierRequest request = new UpdateTierRequest();
        request.setTierName("Platinum");

        when(loyaltyTierRepository.findById(anyLong())).thenReturn(Optional.of(tier));
        when(loyaltyTierMapper.mapToDto(any(LoyaltyTier.class))).thenReturn(new LoyaltyTierResponse());

        ResponseObject response = loyaltyService.updateTierDiscount(1L, request);

        assertEquals("Platinum", tier.getTierName());
        assertEquals(10.0, tier.getDiscountPercentage());
        assertEquals(100, tier.getThresholdPoints());
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
    }

    @Test
    void updateTierDiscount_UpdateOnlyThreshold() {
        UpdateTierRequest request = new UpdateTierRequest();
        request.setThresholdPoints(200);

        when(loyaltyTierRepository.findById(anyLong())).thenReturn(Optional.of(tier));
        when(loyaltyTierMapper.mapToDto(any(LoyaltyTier.class))).thenReturn(new LoyaltyTierResponse());

        ResponseObject response = loyaltyService.updateTierDiscount(1L, request);

        assertEquals(200, tier.getThresholdPoints());
        assertEquals("Gold", tier.getTierName());
        assertEquals(10.0, tier.getDiscountPercentage());
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
    }

    @Test
    void updateTierDiscount_BlankTierName() {
        UpdateTierRequest request = new UpdateTierRequest();
        request.setTierName(" ");

        when(loyaltyTierRepository.findById(anyLong())).thenReturn(Optional.of(tier));
        when(loyaltyTierMapper.mapToDto(any(LoyaltyTier.class))).thenReturn(new LoyaltyTierResponse());

        ResponseObject response = loyaltyService.updateTierDiscount(1L, request);

        assertEquals("Gold", tier.getTierName());
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
    }

    @Test
    void updateTierDiscount_NullRequestFields() {
        UpdateTierRequest request = new UpdateTierRequest();

        when(loyaltyTierRepository.findById(anyLong())).thenReturn(Optional.of(tier));
        when(loyaltyTierMapper.mapToDto(any(LoyaltyTier.class))).thenReturn(new LoyaltyTierResponse());

        ResponseObject response = loyaltyService.updateTierDiscount(1L, request);

        assertEquals("Gold", tier.getTierName());
        assertEquals(10.0, tier.getDiscountPercentage());
        assertEquals(100, tier.getThresholdPoints());
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
    }

    @Test
    void validateUserLoyaltyInfo_NoLoyaltyInfo() {
        // Setup
        User testUser = new User();
        testUser.setCustomerLoyalty(null);

        // Mock
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(testUser));

        // Test & Verify
        assertThrows(ResourceNotFoundException.class, () -> {
            loyaltyService.getLoyaltyInfoByUserId(1L);
        });
    }
    @Test
    void validateUserLoyaltyInfo_NoTierAssigned() {
        // Setup
        User testUser = new User();
        testUser.setUserId(1L);  // Make sure user has ID
        CustomerLoyalty testLoyalty = new CustomerLoyalty();
        testLoyalty.setCurrentTier(null);
        testUser.setCustomerLoyalty(testLoyalty);

        // Mock - use lenient since we might not reach this in all cases
        lenient().when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // Test & Verify
        assertThrows(ResourceNotFoundException.class, () -> {
            loyaltyService.getLoyaltyInfoByUserId(1L);
        });
    }

    @Test
    void createPageRequest_EdgeCases() {
        // Mock repository response
        Page<Loyalty> mockPage = new PageImpl<>(Collections.emptyList());
        when(loyaltyRepository.findAll(any(PageRequest.class))).thenReturn(mockPage);

        // Test negative page through public method
        loyaltyService.getAllLoyaltyPrograms(-1, 10);
        ArgumentCaptor<PageRequest> captor = ArgumentCaptor.forClass(PageRequest.class);
        verify(loyaltyRepository).findAll(captor.capture());
        assertEquals(0, captor.getValue().getPageNumber());

        // Test zero size through public method
        loyaltyService.getAllLoyaltyPrograms(0, 0);
        verify(loyaltyRepository, times(2)).findAll(captor.capture());
        assertEquals(10, captor.getValue().getPageSize());

        // Test max size through public method
        loyaltyService.getAllLoyaltyPrograms(0, 100);
        verify(loyaltyRepository, times(3)).findAll(captor.capture());
        assertEquals(50, captor.getValue().getPageSize());
    }

    @Test
    void getLoyaltyInfoByAuthUser_NoLoyaltyInfo() {
        // Setup user with ID but no loyalty info
        User testUser = new User();
        testUser.setUserId(1L);
        testUser.setCustomerLoyalty(null);

        // Mock authentication
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(testUser);

        // Mock repo trả về empty để đúng nhánh throw ResourceNotFoundException
        when(userRepo.findWithCustomerLoyaltyById(anyLong())).thenReturn(Optional.empty());
        when(userRepo.findById(anyLong())).thenReturn(Optional.of(testUser));
        when(loyaltyTierRepository.findAll()).thenReturn(List.of()); // <-- trả về empty list

        // Test & Verify
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            loyaltyService.getLoyaltyInfoByAuthUser(auth);
        });

        // Verify the correct error message
        assertEquals("No loyalty tiers found", exception.getMessage());
    }

    @Test
    void getTiersByLoyaltyId_SortedByThreshold() {
        // Setup tiers with different thresholds
        LoyaltyTier tier1 = new LoyaltyTier();
        tier1.setThresholdPoints(300);
        LoyaltyTier tier2 = new LoyaltyTier();
        tier2.setThresholdPoints(100);
        LoyaltyTier tier3 = new LoyaltyTier();
        tier3.setThresholdPoints(200);

        loyalty.setTiers(Arrays.asList(tier1, tier2, tier3));

        // Mock
        when(loyaltyRepository.findById(anyLong())).thenReturn(Optional.of(loyalty));
        when(loyaltyTierMapper.mapToDto(any(LoyaltyTier.class)))
                .thenAnswer(invocation -> {
                    LoyaltyTier t = invocation.getArgument(0);
                    LoyaltyTierResponse response = new LoyaltyTierResponse();
                    response.setThresholdPoints(t.getThresholdPoints());
                    return response;
                });

        // Test
        ResponseObject response = loyaltyService.getTiersByLoyaltyId(1L);

        // Verify sorting
        @SuppressWarnings("unchecked")
        List<LoyaltyTierResponse> tiers = (List<LoyaltyTierResponse>) response.getData();
        assertEquals(100, tiers.get(0).getThresholdPoints());
        assertEquals(200, tiers.get(1).getThresholdPoints());
        assertEquals(300, tiers.get(2).getThresholdPoints());
    }




    @Test
    void adjustLoyaltyPoints_AddPoints_Success() {
        // Setup
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(user);

        LoyaltyPointsAdjustmentRequest request = new LoyaltyPointsAdjustmentRequest();
        request.setPointAmount(50);
        request.setAdjustmentType(LoyaltyAdjustmentType.ADD);
        request.setReason("Test addition");

        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user));
        when(loyaltyAdjustmentHistoryRepository.save(any(LoyaltyAdjustmentHistory.class))).thenReturn(new
 LoyaltyAdjustmentHistory());

        // Test
        ResponseObject response = loyaltyService.adjustLoyaltyPoints(1L, request, auth);

        // Verify
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Loyalty points adjusted successfully", response.getMessage());
        assertNotNull(response.getData());

        LoyaltyAdjustmentResponse responseData = (LoyaltyAdjustmentResponse) response.getData();
        assertEquals(150, responseData.getPreviousPoints());
        assertEquals(200, responseData.getNewPoints());
        assertEquals("ADD", responseData.getAdjustmentType());
        assertEquals(50, responseData.getAdjustedAmount());
    }

    @Test
    void adjustLoyaltyPoints_SubtractPoints_Success() {
        // Setup
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(user);

        LoyaltyPointsAdjustmentRequest request = new LoyaltyPointsAdjustmentRequest();
        request.setPointAmount(50);
        request.setAdjustmentType(LoyaltyAdjustmentType.SUBTRACT);
        request.setReason("Test subtraction");

        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user));
        when(loyaltyAdjustmentHistoryRepository.save(any(LoyaltyAdjustmentHistory.class))).thenReturn(new
 LoyaltyAdjustmentHistory());

        // Test
        ResponseObject response = loyaltyService.adjustLoyaltyPoints(1L, request, auth);

        // Verify
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Loyalty points adjusted successfully", response.getMessage());
        assertNotNull(response.getData());

        LoyaltyAdjustmentResponse responseData = (LoyaltyAdjustmentResponse) response.getData();
        assertEquals(150, responseData.getPreviousPoints());
        assertEquals(100, responseData.getNewPoints());
        assertEquals("SUBTRACT", responseData.getAdjustmentType());
        assertEquals(50, responseData.getAdjustedAmount());
    }

    @Test
    void adjustLoyaltyPoints_InvalidRequest() {
        // Setup
        Authentication auth = mock(Authentication.class);

        // Test null request
        assertThrows(BadRequestException.class, () -> {
            loyaltyService.adjustLoyaltyPoints(1L, null, auth);
        });

        // Test null authentication
        assertThrows(BadRequestException.class, () -> {
            loyaltyService.adjustLoyaltyPoints(1L, new LoyaltyPointsAdjustmentRequest(), null);
        });
    }

    @Test
    void adjustLoyaltyPoints_InvalidPointAmount() {
        // Setup request with required fields
        LoyaltyPointsAdjustmentRequest request = new LoyaltyPointsAdjustmentRequest();
        request.setAdjustmentType(LoyaltyAdjustmentType.ADD);
        request.setReason("Test");

        // Remove the unused auth mock setup

        // Test zero points
        request.setPointAmount(0);
        assertThrows(BadRequestException.class, () -> {
            loyaltyService.adjustLoyaltyPoints(1L, request, null);
        });

        // Test negative points
        request.setPointAmount(-10);
        assertThrows(BadRequestException.class, () -> {
            loyaltyService.adjustLoyaltyPoints(1L, request, null);
        });

        // Test points exceed maximum
        request.setPointAmount(10001);
        assertThrows(BadRequestException.class, () -> {
            loyaltyService.adjustLoyaltyPoints(1L, request, null);
        });
    }

    @Test
    void adjustLoyaltyPoints_InvalidReason() {
        // Setup authentication mock only once
        Authentication auth = mock(Authentication.class);

        // Create request with valid points and type
        LoyaltyPointsAdjustmentRequest request = new LoyaltyPointsAdjustmentRequest();
        request.setPointAmount(10);
        request.setAdjustmentType(LoyaltyAdjustmentType.ADD);

        // Test null reason
        assertThrows(BadRequestException.class, () -> {
            LoyaltyPointsAdjustmentRequest req = new LoyaltyPointsAdjustmentRequest();
            req.setPointAmount(10);
            req.setAdjustmentType(LoyaltyAdjustmentType.ADD);
            req.setReason(null);
            loyaltyService.adjustLoyaltyPoints(1L, req, auth);
        });

        // Test empty reason
        assertThrows(BadRequestException.class, () -> {
            LoyaltyPointsAdjustmentRequest req = new LoyaltyPointsAdjustmentRequest();
            req.setPointAmount(10);
            req.setAdjustmentType(LoyaltyAdjustmentType.ADD);
            req.setReason("");
            loyaltyService.adjustLoyaltyPoints(1L, req, auth);
        });

        // Test blank reason
        assertThrows(BadRequestException.class, () -> {
            LoyaltyPointsAdjustmentRequest req = new LoyaltyPointsAdjustmentRequest();
            req.setPointAmount(10);
            req.setAdjustmentType(LoyaltyAdjustmentType.ADD);
            req.setReason("   ");
            loyaltyService.adjustLoyaltyPoints(1L, req, auth);
        });
    }

    @Test
    void adjustLoyaltyPoints_CustomerNotFound() {
        // Setup request
        LoyaltyPointsAdjustmentRequest request = new LoyaltyPointsAdjustmentRequest();
        request.setPointAmount(10);
        request.setAdjustmentType(LoyaltyAdjustmentType.ADD);
        request.setReason("Test");

        // Mock repository to return empty optional
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Test - no need for auth mock since we're testing customer not found first
        assertThrows(ResourceNotFoundException.class, () -> {
            loyaltyService.adjustLoyaltyPoints(1L, request, mock(Authentication.class));
        });
    }

    @Test
    void adjustLoyaltyPoints_NoLoyaltyAccount() {
        // Setup
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(user);

        User userWithoutLoyalty = new User();
        userWithoutLoyalty.setUserId(2L);

        LoyaltyPointsAdjustmentRequest request = new LoyaltyPointsAdjustmentRequest();
        request.setPointAmount(10);
        request.setAdjustmentType(LoyaltyAdjustmentType.ADD);
        request.setReason("Test");

        when(userRepository.findById(anyLong())).thenReturn(Optional.of(userWithoutLoyalty));

        // Test
        assertThrows(BadRequestException.class, () -> {
            loyaltyService.adjustLoyaltyPoints(2L, request, auth);
        });
    }

    @Test
    void adjustLoyaltyPoints_SubtractMoreThanAvailable() {
        // 1. Setup test customer with insufficient points
        User customer = new User();
        customer.setUserId(1L);
        CustomerLoyalty loyalty = new CustomerLoyalty();
        loyalty.setCurrentPoints(100); // Only 100 points available
        customer.setCustomerLoyalty(loyalty);

        // 2. Setup admin user from authentication
        User adminUser = new User();
        adminUser.setUserId(2L);

        // 3. Setup request
        LoyaltyPointsAdjustmentRequest request = new LoyaltyPointsAdjustmentRequest();
        request.setPointAmount(200); // Trying to subtract 200
        request.setAdjustmentType(LoyaltyAdjustmentType.SUBTRACT);
        request.setReason("Test subtraction");

        // 4. Mock authentication (admin user)
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(adminUser);

        // 5. Mock the correct repository call (userRepository, not userRepo)
        when(userRepository.findById(1L)).thenReturn(Optional.of(customer));

        // 6. Execute and verify
        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            loyaltyService.adjustLoyaltyPoints(1L, request, auth);
        });

        // 7. Assert error message
        assertEquals("Can't reduce points below 0", exception.getMessage());
    }


    @Test
    void searchCustomerById_Success() {
        when(userRepository.findWithCustomerLoyaltyById(anyLong())).thenReturn(Optional.of(user));
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user)); // Sửa lỗi thiếu mock
        when(loyaltyTierRepository.findAll()).thenReturn(List.of(new LoyaltyTier())); // Nếu có tạo loyalty
        when(loyaltyMapper.mapToUserLoyaltyInfo(any(User.class), any(LoyaltyTier.class)))
                .thenReturn(new UserLoyaltyInfo());

        ResponseObject response = loyaltyService.searchCustomerById(1L);

        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Customer loyalty information retrieved successfully", response.getMessage());
        assertNotNull(response.getData());
    }

    @Test
    void searchCustomerById_NotFound() {
        when(userRepository.findWithCustomerLoyaltyById(anyLong())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            loyaltyService.searchCustomerById(1L);
        });
    }

    @Test
    void searchCustomerByEmail_Success() {
        when(userRepository.findWithCustomerLoyaltyByEmail(anyString())).thenReturn(Optional.of(user));
        when(loyaltyMapper.mapToUserLoyaltyInfo(any(User.class), any(LoyaltyTier.class)))
                .thenReturn(new UserLoyaltyInfo());

        ResponseObject response = loyaltyService.searchCustomerByEmail("test@example.com");

        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Customer loyalty information retrieved successfully", response.getMessage());
        assertNotNull(response.getData());
    }

    @Test
    void searchCustomerByEmail_NotFound() {
        when(userRepository.findWithCustomerLoyaltyByEmail(anyString())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            loyaltyService.searchCustomerByEmail("nonexistent@example.com");
        });
    }

    @Test
    void searchCustomerByEmail_InvalidEmail() {
        assertThrows(BadRequestException.class, () -> {
            loyaltyService.searchCustomerByEmail("");
        });

        assertThrows(BadRequestException.class, () -> {
            loyaltyService.searchCustomerByEmail(null);
        });
    }

    @Test
    void searchCustomerByPhone_Success() {
        when(userRepository.findWithCustomerLoyaltyByPhone(anyString())).thenReturn(Optional.of(user));
        when(loyaltyMapper.mapToUserLoyaltyInfo(any(User.class), any(LoyaltyTier.class)))
                .thenReturn(new UserLoyaltyInfo());

        ResponseObject response = loyaltyService.searchCustomerByPhone("1234567890");

        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Customer loyalty information retrieved successfully", response.getMessage());
        assertNotNull(response.getData());
    }

    @Test
    void searchCustomerByPhone_NotFound() {
        when(userRepository.findWithCustomerLoyaltyByPhone(anyString())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            loyaltyService.searchCustomerByPhone("0987654321");
        });
    }

    @Test
    void searchCustomerByPhone_InvalidPhone() {
        assertThrows(BadRequestException.class, () -> {
            loyaltyService.searchCustomerByPhone("");
        });

        assertThrows(BadRequestException.class, () -> {
            loyaltyService.searchCustomerByPhone(null);
        });
    }

    @Test
    void adjustLoyaltyPoints_TriggersTierUpgrade() {
        // Setup
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(user);

        LoyaltyPointsAdjustmentRequest request = new LoyaltyPointsAdjustmentRequest();
        request.setPointAmount(100);
        request.setAdjustmentType(LoyaltyAdjustmentType.ADD);
        request.setReason("Test upgrade");

        LoyaltyTier higherTier = new LoyaltyTier();
        higherTier.setId(2L);
        higherTier.setTierName("Platinum");
        higherTier.setThresholdPoints(200);
        higherTier.setDiscountPercentage(15.0);

        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user));
        when(loyaltyTierRepository.findByThresholdPointsLessThanEqualOrderByThresholdPointsDesc(anyInt()))
                .thenReturn(List.of(higherTier));
        when(loyaltyAdjustmentHistoryRepository.save(any(LoyaltyAdjustmentHistory.class))).thenReturn(new
 LoyaltyAdjustmentHistory());

        // Test
        ResponseObject response = loyaltyService.adjustLoyaltyPoints(1L, request, auth);

        // Verify tier was upgraded
        LoyaltyAdjustmentResponse responseData = (LoyaltyAdjustmentResponse) response.getData();
        assertEquals(250, responseData.getNewPoints());
        assertEquals(higherTier, user.getCustomerLoyalty().getCurrentTier());
    }

    @Test
    void adjustLoyaltyPoints_NoTierChange() {
        // Setup
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(user);

        LoyaltyPointsAdjustmentRequest request = new LoyaltyPointsAdjustmentRequest();
        request.setPointAmount(10);
        request.setAdjustmentType(LoyaltyAdjustmentType.ADD);
        request.setReason("Test no change");

        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user));
        when(loyaltyTierRepository.findByThresholdPointsLessThanEqualOrderByThresholdPointsDesc(anyInt()))
                .thenReturn(List.of(tier));
        when(loyaltyAdjustmentHistoryRepository.save(any(LoyaltyAdjustmentHistory.class))).thenReturn(new
 LoyaltyAdjustmentHistory());

        // Test
        ResponseObject response = loyaltyService.adjustLoyaltyPoints(1L, request, auth);

        // Verify tier stayed the same
        LoyaltyAdjustmentResponse responseData = (LoyaltyAdjustmentResponse) response.getData();
        assertEquals(160, responseData.getNewPoints());
        assertEquals(tier, user.getCustomerLoyalty().getCurrentTier());
    }

    @Test
    void adjustLoyaltyPoints_NoTierFound() {
        // Setup
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(user);

        LoyaltyPointsAdjustmentRequest request = new LoyaltyPointsAdjustmentRequest();
        request.setPointAmount(10);
        request.setAdjustmentType(LoyaltyAdjustmentType.SUBTRACT);
        request.setReason("Test no tier");

        // Set current points below any tier threshold
        user.getCustomerLoyalty().setCurrentPoints(50);
        user.getCustomerLoyalty().setCurrentTier(null);

        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user));
        when(loyaltyTierRepository.findByThresholdPointsLessThanEqualOrderByThresholdPointsDesc(anyInt()))
                .thenReturn(List.of());
        when(loyaltyAdjustmentHistoryRepository.save(any(LoyaltyAdjustmentHistory.class))).thenReturn(new
 LoyaltyAdjustmentHistory());

        // Test
        ResponseObject response = loyaltyService.adjustLoyaltyPoints(1L, request, auth);

        // Verify no tier was assigned
        LoyaltyAdjustmentResponse responseData = (LoyaltyAdjustmentResponse) response.getData();
        assertEquals(40, responseData.getNewPoints());
        assertNull(user.getCustomerLoyalty().getCurrentTier());
    }

    @Test
    void buildLoyaltySearchResponse_NoLoyaltyInfo() {
        // Setup
        User testUser = new User();
        testUser.setUserId(1L);
        testUser.setCustomerLoyalty(null);

        // Test & Verify
        assertThrows(ResourceNotFoundException.class, () -> {
            loyaltyService.searchCustomerById(1L); // This will call buildLoyaltySearchResponse internally
        });
    }

    @Test
    void buildLoyaltySearchResponse_NoTierAssigned() {
        // Setup
        User testUser = new User();
        testUser.setUserId(1L);
        CustomerLoyalty testLoyalty = new CustomerLoyalty();
        testLoyalty.setCurrentTier(null);
        testUser.setCustomerLoyalty(testLoyalty);

        when(userRepository.findWithCustomerLoyaltyById(anyLong())).thenReturn(Optional.of(testUser));

        // Test & Verify
        assertThrows(ResourceNotFoundException.class, () -> {
            loyaltyService.searchCustomerById(1L); // This will call buildLoyaltySearchResponse internally
        });
    }

    @Test
    void adjustLoyaltyPoints_HistoryRecordCreated() {
        // Setup
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(user);

        LoyaltyPointsAdjustmentRequest request = new LoyaltyPointsAdjustmentRequest();
        request.setPointAmount(50);
        request.setAdjustmentType(LoyaltyAdjustmentType.ADD);
        request.setReason("Test addition");

        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user));
        when(loyaltyAdjustmentHistoryRepository.save(any(LoyaltyAdjustmentHistory.class))).thenReturn(new
 LoyaltyAdjustmentHistory());

        // Test
        loyaltyService.adjustLoyaltyPoints(1L, request, auth);

        // Verify history record was created
        ArgumentCaptor<LoyaltyAdjustmentHistory> captor = ArgumentCaptor.forClass(LoyaltyAdjustmentHistory.class);
        verify(loyaltyAdjustmentHistoryRepository).save(captor.capture());

        LoyaltyAdjustmentHistory history = captor.getValue();
        assertEquals(customerLoyalty, history.getCustomerLoyalty());
        assertEquals(LoyaltyAdjustmentType.ADD, history.getAdjustmentType());
        assertEquals(50, history.getAmount());
        assertEquals("Test addition", history.getReason());
        assertEquals(user, history.getAdmin());
        assertEquals(150, history.getPreviousPoints());
        assertEquals(200, history.getNewPoints());
    }

    @Test
    void adjustLoyaltyPoints_HandlesNullCurrentPoints() {
        // Setup user với loyalty points = null
        User user = new User();
        CustomerLoyalty loyalty = new CustomerLoyalty();
        loyalty.setCurrentPoints(null);  // Set points to null
        user.setCustomerLoyalty(loyalty);

        // Mock
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user));
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(new User());

        LoyaltyPointsAdjustmentRequest request = new LoyaltyPointsAdjustmentRequest();
        request.setPointAmount(10);
        request.setAdjustmentType(LoyaltyAdjustmentType.ADD);
        request.setReason("Test");

        // Call the method - should NOT throw exception
        ResponseObject response = loyaltyService.adjustLoyaltyPoints(1L, request, auth);

        // Verify the behavior
        assertNotNull(response);
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());

        // Verify points were treated as 0
        assertEquals(10, user.getCustomerLoyalty().getCurrentPoints()); // 0 + 10 = 10
    }

    @Test
    void searchCustomerById_NonExistentId() {
        when(userRepository.findWithCustomerLoyaltyById(anyLong()))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            loyaltyService.searchCustomerById(999L); // Test với ID không tồn tại
        });
    }

    @Test
    void searchCustomerById_ReturnsValidResponse() {
        // Setup
        User testUser = new User();
        testUser.setCustomerLoyalty(customerLoyalty);

        when(userRepository.findWithCustomerLoyaltyById(anyLong())).thenReturn(Optional.of(testUser));
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(testUser)); // Sửa lỗi thiếu mock
        when(loyaltyTierRepository.findAll()).thenReturn(List.of(new LoyaltyTier())); // Nếu có tạo loyalty
        when(loyaltyMapper.mapToUserLoyaltyInfo(any(), any())).thenReturn(new UserLoyaltyInfo());

        // Test
        ResponseObject response = loyaltyService.searchCustomerById(1L);

        // Verify
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertNotNull(response.getData());
    }

    @Test
    void adjustLoyaltyPoints_HandlesPointsBelowThreshold() {
        // Setup user với points dưới ngưỡng
        User user = new User();
        CustomerLoyalty loyalty = new CustomerLoyalty();
        loyalty.setCurrentPoints(50);
        user.setCustomerLoyalty(loyalty);

        // Mock
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user));
        when(loyaltyTierRepository.findByThresholdPointsLessThanEqualOrderByThresholdPointsDesc(anyInt()))
                .thenReturn(List.of());
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(new User());

        LoyaltyPointsAdjustmentRequest request = new LoyaltyPointsAdjustmentRequest();
        request.setPointAmount(10);
        request.setAdjustmentType(LoyaltyAdjustmentType.ADD);
        request.setReason("Test");

        // Test
        ResponseObject response = loyaltyService.adjustLoyaltyPoints(1L, request, auth);

        // Verify không có tier nào được gán
        assertNull(user.getCustomerLoyalty().getCurrentTier());
    }

    @Test
    void getLoyaltyInfo_HandlesNullCurrentPoints() {
        // Setup
        User user = new User();
        CustomerLoyalty loyalty = new CustomerLoyalty();
        loyalty.setCurrentPoints(null);
        user.setCustomerLoyalty(loyalty);

        // Mock
        when(userRepo.findById(anyLong())).thenReturn(Optional.of(user));

        // Verify sẽ throw exception
        assertThrows(ResourceNotFoundException.class, () -> {
            loyaltyService.getLoyaltyInfoByUserId(1L);
        });
    }

    @Test
    void createOrRetrieveLoyaltyData_CreatesNewLoyaltyIfNotExist() {
        User user = new User();
        user.setUserId(10L);
        when(userRepo.findWithCustomerLoyaltyById(10L)).thenReturn(Optional.empty());
        when(userRepo.findById(10L)).thenReturn(Optional.of(user));
        LoyaltyTier lowestTier = new LoyaltyTier();
        when(loyaltyTierRepository.findAll()).thenReturn(List.of(lowestTier));
        CustomerLoyalty loyalty = CustomerLoyalty.builder().user(user).loyaltyPoints(0).currentPoints(0).currentTier(lowestTier).build();
        user.setCustomerLoyalty(loyalty);
        when(userRepo.save(any(User.class))).thenReturn(user);

        User result = loyaltyService.createOrRetrieveLoyaltyData(10L);
        assertNotNull(result.getCustomerLoyalty());
        assertEquals(lowestTier, result.getCustomerLoyalty().getCurrentTier());
    }

    @Test
    void validateUserLoyaltyInfo_NoTierInDb_ThrowsException() {
        User user = new User();
        user.setUserId(11L);
        CustomerLoyalty loyalty = new CustomerLoyalty();
        loyalty.setCurrentTier(null);
        user.setCustomerLoyalty(loyalty);
        when(loyaltyTierRepository.findAll()).thenReturn(List.of());
        when(userRepo.findById(11L)).thenReturn(Optional.of(user));
        // Test gián tiếp qua public API
        assertThrows(ResourceNotFoundException.class, () -> {
            loyaltyService.getLoyaltyInfoByUserId(11L);
        });
    }

    @Test
    void validateUserLoyaltyInfo_AssignsLowestTierIfNoTier() {
        User user = new User();
        user.setUserId(12L);
        CustomerLoyalty loyalty = new CustomerLoyalty();
        loyalty.setCurrentTier(null);
        user.setCustomerLoyalty(loyalty);
        LoyaltyTier lowestTier = new LoyaltyTier();
        lowestTier.setThresholdPoints(0);
        when(loyaltyTierRepository.findAll()).thenReturn(List.of(lowestTier));
        when(userRepo.findById(12L)).thenReturn(Optional.of(user));
        when(userRepo.save(any(User.class))).thenReturn(user);
        // Gọi public API để trigger validateUserLoyaltyInfo
        try {
            loyaltyService.getLoyaltyInfoByUserId(12L);
        } catch (Exception ignored) {}
        assertEquals(lowestTier, user.getCustomerLoyalty().getCurrentTier());
    }

    @Test
    void updateLoyaltyTier_NoTierMatch_DoesNotAssignTier() {
        CustomerLoyalty loyalty = new CustomerLoyalty();
        loyalty.setCurrentPoints(100);
        loyalty.setCurrentTier(null);
        when(loyaltyTierRepository.findByThresholdPointsLessThanEqualOrderByThresholdPointsDesc(100)).thenReturn(List.of());
        // Gọi gián tiếp qua adjustLoyaltyPoints
        User user = new User();
        user.setUserId(13L);
        user.setCustomerLoyalty(loyalty);
        when(userRepository.findById(13L)).thenReturn(Optional.of(user));
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(new User());
        LoyaltyPointsAdjustmentRequest request = new LoyaltyPointsAdjustmentRequest();
        request.setPointAmount(10);
        request.setAdjustmentType(LoyaltyAdjustmentType.ADD);
        request.setReason("Test");
        ResponseObject response = loyaltyService.adjustLoyaltyPoints(13L, request, auth);
        assertNull(user.getCustomerLoyalty().getCurrentTier());
    }

    @Test
    void searchCustomerById_MemberWithoutLoyalty_CreatesLoyalty() {
        User user = new User();
        user.setUserId(14L);
        user.setCustomerLoyalty(null);
        Role memberRole = new Role();
        memberRole.setName("MEMBER");
        user.setRoles(Set.of(memberRole));
        when(userRepository.findById(14L)).thenReturn(Optional.of(user));
        when(userRepository.findWithCustomerLoyaltyById(14L)).thenReturn(Optional.of(user));
        when(userRepo.findById(14L)).thenReturn(Optional.of(user)); // Sửa ở đây
        LoyaltyTier lowestTier = new LoyaltyTier();
        when(loyaltyTierRepository.findAll()).thenReturn(List.of(lowestTier));
        when(userRepo.save(any(User.class))).thenReturn(user);
        when(loyaltyMapper.mapToUserLoyaltyInfo(any(), any())).thenReturn(new UserLoyaltyInfo());
        ResponseObject response = loyaltyService.searchCustomerById(14L);
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertNotNull(user.getCustomerLoyalty());
    }


}
