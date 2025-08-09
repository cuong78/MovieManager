package com.group5.movietheater.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.group5.movietheater.entity.FoodComboItem;
import com.group5.movietheater.entity.FoodItem;

@Repository
public interface FoodComboItemRepository extends JpaRepository<FoodComboItem, Long> {
    boolean existsByFoodItem(FoodItem foodItem);
    
    // Kiểm tra xem FoodItem có được sử dụng trong FoodCombo active hay không
    @Query("SELECT CASE WHEN COUNT(fci) > 0 THEN true ELSE false END FROM FoodComboItem fci WHERE fci.foodItem = :foodItem AND fci.combo.status = true")
    boolean existsByFoodItemInActiveCombos(@Param("foodItem") FoodItem foodItem);
}
