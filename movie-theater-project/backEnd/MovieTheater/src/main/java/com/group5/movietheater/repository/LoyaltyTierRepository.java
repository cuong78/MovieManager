package com.group5.movietheater.repository;

import java.util.List;
import java.util.Optional;

import com.group5.movietheater.entity.Loyalty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.group5.movietheater.entity.LoyaltyTier;

@Repository
public interface LoyaltyTierRepository extends JpaRepository<LoyaltyTier, Long> {
    Optional<LoyaltyTier> findByTierName(String tierName);

    List<LoyaltyTier> findByThresholdPointsLessThanEqualOrderByThresholdPointsDesc(Integer thresholdPoints);

    List<LoyaltyTier> findByLoyaltyProgramOrderByRankLevelAsc(Loyalty activeLoyalty);

    Optional <LoyaltyTier> findByLoyaltyProgramAndRankLevel(Loyalty activeLoyalty, int i);
}
