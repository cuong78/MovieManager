package com.group5.movietheater.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;

import lombok.*;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Coupon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "code",
            nullable = false,
            unique   = true,
            length   = 50)
    private String code;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal discountValue; // Always treated as percentage

    @Column
    private LocalDateTime expirationDate;

    @Column
    private Integer usageLimit;

    @Column(nullable = false)
    private int usageCount = 0;

    @Column(nullable = false)
    private boolean status = true;

    public void incrementUsage() {
        this.usageCount++;

        if ((usageLimit != null && usageCount >= usageLimit)
                || (expirationDate != null && LocalDateTime.now().isAfter(expirationDate))) {
            this.status = false;
        }
    }

    public boolean isValid() {
        boolean notExpired = expirationDate == null || LocalDateTime.now().isBefore(expirationDate);
        boolean underLimit = usageLimit == null || usageCount < usageLimit;
        return status && notExpired && underLimit;
    }
}
