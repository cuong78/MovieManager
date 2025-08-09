package com.group5.movietheater.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.group5.movietheater.entity.EmployeeSchedule;
import com.group5.movietheater.entity.Schedule;
import com.group5.movietheater.entity.User;

@Repository
public interface EmployeeScheduleRepository extends JpaRepository<EmployeeSchedule, Long> {
    List<EmployeeSchedule> findByWorkDate(LocalDate workDate);

    List<EmployeeSchedule> findByUserAndWorkDateBetween(User user, LocalDate start, LocalDate end);

    List<EmployeeSchedule> findByScheduleAndWorkDate(Schedule schedule, LocalDate workDate);

    List<EmployeeSchedule> findByWorkDateBetween(LocalDate start, LocalDate end);

    List<EmployeeSchedule> findByUserAndWorkDate(User user, LocalDate date);

    long countByUserAndWorkDateBetween(User employee, LocalDate startDate, LocalDate endDate);

    int countByUserAndWorkDate(User employee, LocalDate date);

    long countByScheduleAndWorkDate(Schedule schedule, LocalDate date);
}
