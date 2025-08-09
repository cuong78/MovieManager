package com.group5.movietheater.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.group5.movietheater.entity.FoodItem;
import com.group5.movietheater.entity.FoodItemPurchaseHistory;

@Repository
public interface FoodItemPurchaseHistoryRepository extends JpaRepository<FoodItemPurchaseHistory, Long> {

    @Query("SELECT fph FROM FoodItemPurchaseHistory fph WHERE fph.purchaseDate BETWEEN :startDate AND :endDate")
    List<FoodItemPurchaseHistory> findByPurchaseDateBetween(
            @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
