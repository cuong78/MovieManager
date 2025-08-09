package com.group5.movietheater.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.group5.movietheater.entity.FoodItem;

@Repository
public interface FoodItemRepository extends JpaRepository<FoodItem, Long> {
    boolean existsByNameIgnoreCase(String name);
    
    // Chỉ tìm food items có status = true (active)
    @Query("SELECT f FROM FoodItem f WHERE f.status = true")
    List<FoodItem> findAllActive();
    
    @Query("SELECT f FROM FoodItem f WHERE f.foodItemId = :id AND f.status = true")
    Optional<FoodItem> findActiveById(@Param("id") Long id);
    
    @Query("SELECT CASE WHEN COUNT(f) > 0 THEN true ELSE false END FROM FoodItem f WHERE LOWER(f.name) = LOWER(:name) AND f.status = true")
    boolean existsByNameIgnoreCaseAndActive(@Param("name") String name);
}
