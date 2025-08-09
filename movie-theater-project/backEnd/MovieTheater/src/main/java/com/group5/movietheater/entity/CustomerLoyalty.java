package com.group5.movietheater.entity;

import jakarta.persistence.*;

import lombok.*;

@Entity
@Table(name = "customer_loyalty")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CustomerLoyalty {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private Integer loyaltyPoints = 0;

    @Column(nullable = false)
    private Integer currentPoints = 0; // Corrected: changed 'curentPoints' to 'currentPoints'

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_tier_id")
    private LoyaltyTier currentTier;

    public CustomerLoyalty(User user, Integer loyaltyPoints, Integer currentPoints, LoyaltyTier currentTier) {
        this.user = user;
        this.loyaltyPoints = loyaltyPoints;
        this.currentPoints = currentPoints; // Corrected here too
        this.currentTier = currentTier;
    }

    // Các trường khác liên quan đến loyalty nếu cần
}
