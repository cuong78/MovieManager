package com.group5.movietheater.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.request.ShiftAvailabilityRequest;
import com.group5.movietheater.dto.response.EmployeeScheduleResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.dto.response.SalaryResponse;
import com.group5.movietheater.dto.response.ShiftInfoResponse;
import com.group5.movietheater.dto.response.ShiftRegisterResult;
import com.group5.movietheater.service.EmployeeScheduleService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/employee-schedule")
@RequiredArgsConstructor
@SecurityRequirement(name = "api")
@EnableMethodSecurity
public class EmployeeScheduleController {
    private final EmployeeScheduleService employeeScheduleService;

    @PostMapping("/salaries/calculate")
    @PreAuthorize("hasAuthority('EMPLOYEE_MANAGE')")
    @Operation(summary = "Admin used  ")
    public ResponseEntity<ResponseObject> triggerSalaryCalculation() {
        employeeScheduleService.calculateAndSaveMonthlySalaries();
        return ResponseEntity.ok().body(new ResponseObject(200, "Salary calculation completed", null));
    }

    @GetMapping("/salary")
    @PreAuthorize("hasAuthority('EMPLOYEE_MANAGE')")
    @Operation(summary = "Admin used tính lương ")
    public ResponseEntity<ResponseObject> calculateSalaries(@RequestParam int year, @RequestParam int month) {

        List<SalaryResponse> salaries = employeeScheduleService.calculateSalaries(year, month);

        return ResponseEntity.ok().body(new ResponseObject(200, "Success", salaries));
    }

    @PostMapping("/generate-weekly")
    @PreAuthorize("hasAnyAuthority('EMPLOYEE_MANAGE')")
    @Operation(summary = "Admin used , Register cho tuần sau (từ thứ 2 đến chủ nhật)")
    public ResponseEntity<String> autoGenerateWeeklyScheduleUsingAvailability() {
        employeeScheduleService.autoAssignEmployees();
        return ResponseEntity.ok("Lịch ca làm đã được tạo cho tuần sau (từ thứ 2 đến chủ nhật).");
    }

    @GetMapping("/getUserSchedule")
    @PreAuthorize("hasAuthority('EMPLOYEE_SCHEDULE')")
    @Operation(summary = "Member used , get Shedule")
    public ResponseEntity<ResponseObject> getUserSchedule(
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok()
                .body(new ResponseObject(200, "", employeeScheduleService.getSchedulesForUser(username, start, end)));
    }

    @GetMapping("/test-email-warning")
    @Operation(summary = "NO")
    public ResponseEntity<String> testEmailWarning() {
        employeeScheduleService.sendReminderEmailIfNotRegistered();
        return ResponseEntity.ok("Đã gửi thử email cảnh báo.");
    }

    @GetMapping("/allSchedules")
    @PreAuthorize("hasAuthority('EMPLOYEE_MANAGE')")
    @Operation(summary = "admin used , get All schedule employees")
    public ResponseEntity<ResponseObject> getAllSchedules(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        List<EmployeeScheduleResponse> schedules = employeeScheduleService.getAllSchedulesForAllEmployees(start, end);

        return ResponseEntity.ok().body(new ResponseObject(200, "", schedules));
    }

    @GetMapping("/next-week")
    @PreAuthorize("hasAuthority('EMPLOYEE_SCHEDULE')")
    @Operation(summary = "Employee used, view shifts for the next week (Monday to Sunday) with registration status")
    public ResponseEntity<ResponseObject> getNextWeekShifts() {
        List<ShiftInfoResponse> shifts = employeeScheduleService.getNextWeekShiftsInfo();

        return ResponseEntity.ok()
                .body(new ResponseObject(200, "Lịch ca làm việc tuần sau (từ thứ 2 đến chủ nhật)", shifts));
    }

    @PostMapping("/register")
    @PreAuthorize("hasAnyAuthority('EMPLOYEE_REGISTER')")
    @Operation(summary = "Member used , REGISTER Shedule")
    public ResponseEntity<List<ShiftRegisterResult>> registerAvailability(
            @RequestBody ShiftAvailabilityRequest request) {
        List<ShiftRegisterResult> result = employeeScheduleService.registerAvailability(request);
        return ResponseEntity.ok(result);
    }
}
