package com.group5.movietheater.entity;

import jakarta.persistence.*;

import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BookingFoodCombo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bookingFoodComboId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    @ManyToOne(optional = false)
    @JoinColumn(name = "food_combo_id")
    private FoodCombo combo;

    @Column(nullable = false)
    private Integer quantity;
}
