package com.group5.movietheater.repository;

import java.util.List;
import java.util.Optional;

import jakarta.validation.constraints.NotBlank;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.group5.movietheater.entity.FoodCombo;

@Repository
public interface FoodComboRepository extends JpaRepository<FoodCombo, Long> {
    boolean existsByNameIgnoreCase(@NotBlank(message = "Name must not be blank") String name);
    
    // Chỉ tìm food combos có status = true (active)
    @Query("SELECT f FROM FoodCombo f WHERE f.status = true")
    List<FoodCombo> findAllActive();
    
    @Query("SELECT f FROM FoodCombo f WHERE f.foodComboId = :id AND f.status = true")
    Optional<FoodCombo> findActiveById(@Param("id") Long id);
    
    @Query("SELECT CASE WHEN COUNT(f) > 0 THEN true ELSE false END FROM FoodCombo f WHERE LOWER(f.name) = LOWER(:name) AND f.status = true")
    boolean existsByNameIgnoreCaseAndActive(@Param("name") String name);
}
