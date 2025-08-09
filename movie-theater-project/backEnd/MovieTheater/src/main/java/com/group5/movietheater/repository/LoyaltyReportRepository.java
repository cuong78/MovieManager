package com.group5.movietheater.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.group5.movietheater.entity.CustomerLoyalty;

@Repository
public interface LoyaltyReportRepository extends JpaRepository<CustomerLoyalty, Long> {

	@Query("""
		SELECT COUNT(cl)
		FROM CustomerLoyalty cl
		WHERE cl.currentTier.loyaltyProgram.id = :loyaltyId
	""")
	int countMembersByLoyalty(Long loyaltyId);

	// Điểm tích lũy (EARNED)
	@Query("""
	SELECT SUM(ph.amount)
	FROM PointHistory ph
	WHERE ph.type = 'EARNED'
	AND ph.user.userId IN (
		SELECT cl.user.userId FROM CustomerLoyalty cl
		WHERE cl.currentTier.loyaltyProgram.id = :loyaltyId
	)
	AND ph.dateTime >= :startDate
	AND ph.dateTime <= :endDate
""")
	Long getPointsEarnedByLoyalty(Long loyaltyId, LocalDateTime startDate, LocalDateTime endDate);

	// Điểm đã xài (USE_FOR_BOOKING)
	@Query("""
	SELECT SUM(ph.amount)
	FROM PointHistory ph
	WHERE ph.type = 'USE_FOR_BOOKING'
	AND ph.user.userId IN (
		SELECT cl.user.userId FROM CustomerLoyalty cl
		WHERE cl.currentTier.loyaltyProgram.id = :loyaltyId
	)
	AND ph.dateTime >= :startDate
	AND ph.dateTime <= :endDate
""")
	Long getPointsUsedByLoyalty(Long loyaltyId, LocalDateTime startDate, LocalDateTime endDate);

	@Query(
			"""
        SELECT cl.currentTier.tierName, COUNT(cl)
        FROM CustomerLoyalty cl
        WHERE cl.currentTier.loyaltyProgram.id = :loyaltyId
        GROUP BY cl.currentTier.tierName
    """)
	List<Object[]> getTierDistributionByLoyalty(Long loyaltyId);

	@Query("""
    SELECT SUM(ph.amount)
    FROM PointHistory ph
    WHERE ph.type = 'EARNED'
    AND ph.user.userId IN (
        SELECT cl.user.userId FROM CustomerLoyalty cl
        WHERE cl.currentTier.loyaltyProgram.id = :loyaltyId
    )
""")
	Long getPointsEarnedByLoyalty(Long loyaltyId);

	@Query("""
    SELECT SUM(ph.amount)
    FROM PointHistory ph
    WHERE ph.type = 'USE_FOR_BOOKING'
    AND ph.user.userId IN (
        SELECT cl.user.userId FROM CustomerLoyalty cl
        WHERE cl.currentTier.loyaltyProgram.id = :loyaltyId
    )
""")
	Long getPointsUsedByLoyalty(Long loyaltyId);

}