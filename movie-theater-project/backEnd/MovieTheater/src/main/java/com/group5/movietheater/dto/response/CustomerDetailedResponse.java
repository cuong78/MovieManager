package com.group5.movietheater.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerDetailedResponse {
    private Long userId;
    private String username;
    private String fullName;
    private String email;
    private String phone;
    private String identityCard;
    private String address;
    private LocalDate dateOfBirth;
    private String status;
    private List<String> roles;
    private String loyaltyTier;
    private Integer bookingCount;
    private BigDecimal totalSpending;
    private LocalDateTime lastOrderDate;
}
