package com.group5.movietheater.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.group5.movietheater.entity.Promotion;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Long> {

    List<Promotion> findByStartDateLessThanEqualAndEndDateGreaterThan(LocalDateTime now1, LocalDateTime now2);

    Page<Promotion> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            String titleKeyword, String detailKeyword, Pageable pageable);

    List<Promotion> findByStatusTrue();
}
