package com.group5.movietheater.entity;

import jakarta.persistence.*;

import lombok.*;

@Entity
@Table(name = "loyalty_tier")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoyaltyTier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String tierName; // E.g., "Bronze", "Silver", "Gold", "Platinum"

    @Column(nullable = false)
    private Integer thresholdPoints; // E.g., 100 for Bronze, 300 for Silver

    @Column(nullable = false)
    private Double discountPercentage; // E.g., 3.0 for Bronze, 5.0 for Silver

    @Column(nullable = false)
    private Integer rankLevel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loyalty_program_id", nullable = false)
    private Loyalty loyaltyProgram; // Liên kết tới chương trình Loyalty mà tier này thuộc về

    // Constructor để Spring Data JPA có thể khởi tạo
    public LoyaltyTier(
            String tierName,
            Integer thresholdPoints,
            Double discountPercentage,
            Loyalty loyaltyProgram,
            Integer rankLevel) {
        this.tierName = tierName;
        this.thresholdPoints = thresholdPoints;
        this.discountPercentage = discountPercentage;
        this.loyaltyProgram = loyaltyProgram;
        this.rankLevel = rankLevel;
    }
}
