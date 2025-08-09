package com.group5.movietheater.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.*;

import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FoodItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long foodItemId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal purchasePrice;

    @Column
    private LocalDate purchaseDate;

    @Column(nullable = false)
    private Integer quantityAvailable;

    @Column
    private String imageUrl;

    @Builder.Default
    @Column(nullable = false)
    private Boolean status = true; // true = active, false = deleted
}
