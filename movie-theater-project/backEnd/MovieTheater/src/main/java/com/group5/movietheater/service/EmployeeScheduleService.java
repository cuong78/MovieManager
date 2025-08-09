package com.group5.movietheater.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.group5.movietheater.dto.request.ShiftAvailabilityRequest;
import com.group5.movietheater.dto.response.EmployeeScheduleResponse;
import com.group5.movietheater.dto.response.SalaryResponse;
import com.group5.movietheater.dto.response.ShiftInfoResponse;
import com.group5.movietheater.dto.response.ShiftRegisterResult;
import com.group5.movietheater.entity.User;

public interface EmployeeScheduleService {
    List<ShiftRegisterResult> registerAvailability(ShiftAvailabilityRequest request);

    Long countShiftsLastWeek(User user);

    void autoAssignEmployees();

    List<EmployeeScheduleResponse> getSchedulesForUser(String username, LocalDate start, LocalDate end);

    void sendReminderEmailIfNotRegistered();

    List<EmployeeScheduleResponse> getAllSchedulesForAllEmployees(LocalDate start, LocalDate end);

    List<SalaryResponse> calculateSalaries(int year, int month);

    void calculateAndSaveMonthlySalaries();

    List<ShiftInfoResponse> getNextWeekShiftsInfo();

    BigDecimal calculateTotalSalaryForMonth(int year, int month);

    BigDecimal calculateTotalSalaryForDateRange(LocalDate startDate, LocalDate endDate);

}
