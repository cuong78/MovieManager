package com.group5.movietheater.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.group5.movietheater.entity.MonthlyBalance;

@Repository
public interface MonthlyBalanceRepository extends JpaRepository<MonthlyBalance, Long> {

    /**
     * Find a monthly balance by year and month
     *
     * @param year The year
     * @param month The month (1-12)
     * @return Optional containing the monthly balance if found
     */
    Optional<MonthlyBalance> findByYearAndMonth(Integer year, Integer month);

    default Optional<MonthlyBalance> findPreviousMonthBalance(Integer year, Integer month) {
        // If month is January (1), we need to look at December (12) of the previous year
        if (month == 1) {
            return findByYearAndMonth(year - 1, 12);
        } else {
            // Otherwise, look at the previous month of the same year
            return findByYearAndMonth(year, month - 1);
        }
    }
}
