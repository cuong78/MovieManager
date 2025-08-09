package com.group5.movietheater.serviceimpl;

import static com.group5.movietheater.constant.PredefinedRole.MEMBER_ROLE;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.Locale;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.group5.movietheater.dto.request.CustomerFilterRequest;
import com.group5.movietheater.dto.response.CustomerDetailedResponse;
import com.group5.movietheater.entity.Booking;
import com.group5.movietheater.entity.CustomerLoyalty;
import com.group5.movietheater.entity.User;
import com.group5.movietheater.repository.BookingRepository;
import com.group5.movietheater.repository.CustomerLoyaltyRepository;
import com.group5.movietheater.repository.UserRepository;
import com.group5.movietheater.service.CustomerFilterService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerFilterServiceImpl implements CustomerFilterService {

    // Constants for sort direction
    private static final String SORT_DIRECTION_ASC = "asc";
    private static final String BOOKING_COUNT_SORT = "bookingCount";
    private static final String LAST_ORDER_DATE_SORT = "lastOrderDate";
    private static final String LOYALTY_TIER_SORT = "loyaltyTier";

    private final UserRepository userRepository;
    private final CustomerLoyaltyRepository customerLoyaltyRepository;
    private final BookingRepository bookingRepository;

    @Override
    public Page<CustomerDetailedResponse> filterCustomers(CustomerFilterRequest request) {
        List<User> allUsers = userRepository.findAll();
        List<CustomerDetailedResponse> results = new ArrayList<>();

        for (User user : allUsers) {
            // Fix: Position literal first in comparison
            boolean isCustomer = user.getRoles().stream()
                    .anyMatch(role -> MEMBER_ROLE.equalsIgnoreCase(role.getName()));
            if (!isCustomer) continue;

            CustomerLoyalty loyalty = customerLoyaltyRepository.findByUser(user).orElse(null);
            List<Booking> bookings = bookingRepository.findAllByUser(user);

            int bookingCount = bookings.size();
            BigDecimal totalSpending = bookings.stream()
                    .filter(b -> b.getTotalPrice() != null)
                    .map(Booking::getTotalPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // Fix: Use Locale.ROOT for case conversions
            String keyword = Optional.ofNullable(request.getKeyword())
                    .orElse("")
                    .toLowerCase(Locale.ROOT);

            boolean matchKeyword = (user.getFullName() != null
                    && user.getFullName().toLowerCase(Locale.ROOT).contains(keyword))
                    || (user.getEmail() != null
                    && user.getEmail().toLowerCase(Locale.ROOT).contains(keyword))
                    || (user.getPhone() != null
                    && user.getPhone().toLowerCase(Locale.ROOT).contains(keyword));

            if (!keyword.isEmpty() && !matchKeyword) continue;

            if (request.getLoyaltyTier() != null
                    && (loyalty == null
                    || loyalty.getCurrentTier() == null
                    || !loyalty.getCurrentTier().getTierName().equalsIgnoreCase(request.getLoyaltyTier()))) {
                continue;
            }

            if (request.getMinBookingCount() != null && bookingCount < request.getMinBookingCount()) continue;
            if (request.getMaxBookingCount() != null && bookingCount > request.getMaxBookingCount()) continue;
            if (request.getMinTotalSpending() != null && totalSpending.compareTo(request.getMinTotalSpending()) < 0)
                continue;
            if (request.getMaxTotalSpending() != null && totalSpending.compareTo(request.getMaxTotalSpending()) > 0)
                continue;

            CustomerDetailedResponse detailed = CustomerDetailedResponse.builder()
                    .userId(user.getUserId())
                    .username(user.getUsername())
                    .fullName(user.getFullName())
                    .email(user.getEmail())
                    .phone(user.getPhone())
                    .identityCard(user.getIdentityCard())
                    .address(user.getAddress())
                    .dateOfBirth(user.getDateOfBirth())
                    .status(user.getStatus().name())
                    .roles(user.getRoles().stream().map(role -> role.getName()).toList())
                    .loyaltyTier(
                            loyalty != null && loyalty.getCurrentTier() != null
                                    ? loyalty.getCurrentTier().getTierName()
                                    : null)
                    .bookingCount(bookingCount)
                    .totalSpending(totalSpending)
                    .lastOrderDate(bookings.stream()
                            .map(Booking::getBookingDate)
                            .filter(Objects::nonNull)
                            .max(LocalDateTime::compareTo)
                            .orElse(null))
                    .build();

            results.add(detailed);
        }

        Comparator<CustomerDetailedResponse> comparator = null;
        // Fix: Use constant for string comparison
        boolean ascending = SORT_DIRECTION_ASC.equalsIgnoreCase(request.getSortDirection());

        if (request.getSortBy() != null) {
            // Fix: Add default case to switch statement
            switch (request.getSortBy()) {
                case BOOKING_COUNT_SORT -> comparator = Comparator.comparing(CustomerDetailedResponse::getBookingCount);
                case LAST_ORDER_DATE_SORT -> comparator = Comparator.comparing(
                        CustomerDetailedResponse::getLastOrderDate, Comparator.nullsLast(LocalDateTime::compareTo));
                case LOYALTY_TIER_SORT -> comparator = Comparator.comparing(
                        CustomerDetailedResponse::getLoyaltyTier, Comparator.nullsLast(String::compareToIgnoreCase));
                default -> {
                    // Handle unknown sort fields - could log a warning or use default sort
                    // For now, we'll sort by userId as a fallback
                    comparator = Comparator.comparing(CustomerDetailedResponse::getUserId);
                }
            }
            if (comparator != null && !ascending) {
                comparator = comparator.reversed();
            }
            if (comparator != null) {
                results.sort(comparator);
            }
        }

        int page = Optional.ofNullable(request.getPage()).orElse(0);
        int size = Optional.ofNullable(request.getSize()).orElse(10);
        int start = Math.min(page * size, results.size());
        int end = Math.min(start + size, results.size());
        List<CustomerDetailedResponse> pageContent = results.subList(start, end);

        return new PageImpl<>(pageContent, PageRequest.of(page, size), results.size());
    }

    @Override
    public ResponseEntity<Resource> exportCustomersToCSV(CustomerFilterRequest request) {
        List<CustomerDetailedResponse> filtered = filterCustomers(request).getContent(); // No pagination

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(out);

        writer.println(
                "User ID,Username,Full Name,Email,Phone,Identity Card,Address,Date of Birth,Status,Roles,Loyalty Tier,Booking Count,Total Spending,Last Order Date");

        for (CustomerDetailedResponse customer : filtered) {
            writer.printf(
                    "%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%d,%.2f,%s\n",
                    customer.getUserId(),
                    escapeCsv(customer.getUsername()),
                    escapeCsv(customer.getFullName()),
                    escapeCsv(customer.getEmail()),
                    escapeCsv("\"" + customer.getPhone() + "\""),
                    escapeCsv(customer.getIdentityCard()),
                    escapeCsv(customer.getAddress()),
                    customer.getDateOfBirth() != null ? customer.getDateOfBirth() : "",
                    customer.getStatus(),
                    escapeCsv(String.join(" | ", customer.getRoles())),
                    escapeCsv(customer.getLoyaltyTier()),
                    customer.getBookingCount(),
                    customer.getTotalSpending(),
                    customer.getLastOrderDate() != null ? customer.getLastOrderDate() : "");
        }

        writer.flush();

        ByteArrayResource resource = new ByteArrayResource(out.toByteArray());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=customers.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(resource);
    }

    @Override
    public String escapeCsv(String input) {
        if (input == null) return "";
        if (input.contains(",") || input.contains("\"") || input.contains("\n") || input.startsWith("0")) {
            return "\"" + input.replace("\"", "\"\"") + "\"";
        }
        return input;
    }
}