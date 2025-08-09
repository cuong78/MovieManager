package com.group5.movietheater.repository;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.group5.movietheater.entity.Loyalty;
import com.group5.movietheater.enums.LoyaltyProgramStatus;

public interface LoyaltyRepository extends JpaRepository<Loyalty, Long> {

    Optional<Loyalty> findById(Long id);

    Page<Loyalty> findByStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            LoyaltyProgramStatus status, LocalDate startDate, LocalDate endDate, Pageable pageable);

    Optional <Loyalty> findByStatus(LoyaltyProgramStatus loyaltyProgramStatus);
}
