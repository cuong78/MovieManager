package com.group5.movietheater.entity;

import java.math.BigDecimal;
import java.time.YearMonth;

import jakarta.persistence.*;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "monthly_balance")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyBalance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer year;

    @Column(nullable = false)
    private Integer month;

    @Column(nullable = false)
    private BigDecimal endingBalance;

    // Utility method to get the YearMonth
    public YearMonth getYearMonth() {
        return YearMonth.of(year, month);
    }

    // Utility method to set from YearMonth
    public void setYearMonth(YearMonth yearMonth) {
        this.year = yearMonth.getYear();
        this.month = yearMonth.getMonthValue();
    }
}
