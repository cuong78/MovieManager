package com.group5.movietheater.entity;

import jakarta.persistence.*;

import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FoodComboItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "combo_id")
    private FoodCombo combo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "food_item_id")
    private FoodItem foodItem;

    @Column(nullable = false)
    private int quantity;

    public FoodComboItem(FoodCombo combo, FoodItem foodItem, int quantity) {
        this.combo = combo;
        this.foodItem = foodItem;
        this.quantity = quantity;
    }
}
