package com.group5.movietheater.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FoodCombo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long foodComboId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    @Builder.Default
    private boolean limitedQuantity = false;

    @Column
    private Integer quantityAvailable;

    @Column(length = 255)
    private String description;

    @Column
    private String imageUrl;

    @Builder.Default
    @Column(nullable = false)
    private Boolean status = true; // true = active, false = deleted

    @OneToMany(mappedBy = "combo", cascade = CascadeType.ALL)
    @Builder.Default
    private List<BookingFoodCombo> bookings = new ArrayList<>();

    @OneToMany(mappedBy = "combo", cascade = CascadeType.ALL)
    @Builder.Default
    private List<FoodComboItem> items = new ArrayList<>();
}
