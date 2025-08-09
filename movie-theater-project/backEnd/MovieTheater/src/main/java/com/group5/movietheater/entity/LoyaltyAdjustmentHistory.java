package com.group5.movietheater.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

import org.hibernate.annotations.CreationTimestamp;

import com.group5.movietheater.enums.LoyaltyAdjustmentType;

import lombok.*;

@Entity
@Table(name = "loyalty_adjustment_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoyaltyAdjustmentHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_loyalty_id", nullable = false)
    private CustomerLoyalty customerLoyalty;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LoyaltyAdjustmentType adjustmentType;

    @Column(nullable = false)
    private int amount;

    @Column(nullable = false)
    private String reason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id", nullable = false)
    private User admin;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime adjustmentDate;

    @Column(nullable = false)
    private int previousPoints;

    @Column(nullable = false)
    private int newPoints;
}
