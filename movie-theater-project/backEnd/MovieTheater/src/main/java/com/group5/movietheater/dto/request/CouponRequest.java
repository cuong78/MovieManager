package com.group5.movietheater.dto.request;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.*;

import lombok.Data;

@Data
public class CouponRequest {
    @NotBlank(message = "Name must not be blank")
    private String name;

    private String code; // Optional

    @NotNull(message = "Discount value must not be null")
    @DecimalMin(value = "0.01", message = "Discount must be greater than 0%")
    @DecimalMax(value = "100.00", message = "Discount cannot exceed 100%")
    private BigDecimal discountValue;

    private LocalDateTime expirationDate;
    private Integer usageLimit;
}
