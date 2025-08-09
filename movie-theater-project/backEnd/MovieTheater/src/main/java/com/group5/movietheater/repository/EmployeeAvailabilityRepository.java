package com.group5.movietheater.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.group5.movietheater.entity.EmployeeAvailability;
import com.group5.movietheater.entity.User;

@Repository
public interface EmployeeAvailabilityRepository extends JpaRepository<EmployeeAvailability, Long> {

    List<EmployeeAvailability> findByDate(LocalDate date);

    boolean existsByUserUserIdAndDate(Long userId, LocalDate date);

    List<EmployeeAvailability> findByUserAndDateBetween(User user, LocalDate start, LocalDate end);
}
