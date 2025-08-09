 package com.group5.movietheater.controller;

 import com.fasterxml.jackson.databind.ObjectMapper;
 import com.group5.movietheater.dto.request.ShiftAvailabilityRequest;
 import com.group5.movietheater.dto.response.*;
 import com.group5.movietheater.service.EmployeeScheduleService;
 import com.group5.movietheater.serviceimpl.EmployeeScheduleServiceImpl;
 import org.junit.jupiter.api.Test;
 import org.junit.jupiter.api.extension.ExtendWith;
 import org.mockito.InjectMocks;
 import org.mockito.Mock;
 import org.mockito.Mockito;
 import org.mockito.junit.jupiter.MockitoExtension;
 import org.springframework.security.core.Authentication;
 import org.springframework.security.core.context.SecurityContext;
 import org.springframework.security.core.context.SecurityContextHolder;
 import org.springframework.http.ResponseEntity;
 import org.springframework.security.core.Authentication;
 import org.springframework.security.core.context.SecurityContextHolder;
 import org.springframework.security.test.context.support.WithMockUser;
 import org.springframework.test.web.servlet.MockMvc;

 import java.time.LocalDate;
 import java.util.Collections;
 import java.util.List;

 import static org.junit.jupiter.api.Assertions.assertEquals;
 import static org.mockito.ArgumentMatchers.any;
 import static org.mockito.ArgumentMatchers.eq;
 import static org.mockito.Mockito.mock;
 import static org.mockito.Mockito.when;
 import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
 import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

 @ExtendWith(MockitoExtension.class)
 public class EmployeeScheduleControllerTest {

     @Mock
     private EmployeeScheduleService employeeScheduleService;

     @InjectMocks
     private EmployeeScheduleController controller;

     @Test
     void triggerSalaryCalculation_shouldReturnSuccess() {
         ResponseEntity<ResponseObject> response = controller.triggerSalaryCalculation();

         assertEquals(200, response.getBody().getStatusCode());
         assertEquals("Salary calculation completed", response.getBody().getMessage());
     }

     @Test
     void calculateSalaries_shouldReturnSuccess() {
         List<SalaryResponse> salaryList = List.of(new SalaryResponse());
         when(employeeScheduleService.calculateSalaries(2024, 7)).thenReturn(salaryList);

         ResponseEntity<ResponseObject> response = controller.calculateSalaries(2024, 7);

         assertEquals(200, response.getBody().getStatusCode());
         assertEquals("Success", response.getBody().getMessage());
         assertEquals(salaryList, response.getBody().getData());
     }

     @Test
     void autoGenerateWeeklyScheduleUsingAvailability_shouldReturnSuccess() {
         ResponseEntity<String> response = controller.autoGenerateWeeklyScheduleUsingAvailability();

         assertEquals("Lịch ca làm đã được tạo cho tuần sau (từ thứ 2 đến chủ nhật).", response.getBody());
     }

     @Test
     void testEmailWarning_shouldReturnSuccess() {
         ResponseEntity<String> response = controller.testEmailWarning();

         assertEquals("Đã gửi thử email cảnh báo.", response.getBody());
     }

     @Test
     void getUserSchedule_shouldReturnSuccess() {
         // Mock SecurityContext
         Authentication auth = mock(Authentication.class);
         when(auth.getName()).thenReturn("user@example.com");

         SecurityContext securityContext = mock(SecurityContext.class);
         when(securityContext.getAuthentication()).thenReturn(auth);
         SecurityContextHolder.setContext(securityContext);

         List<EmployeeScheduleResponse> mockSchedules = List.of(new EmployeeScheduleResponse());
         when(employeeScheduleService.getSchedulesForUser("user@example.com",
                 LocalDate.of(2024, 7, 22), LocalDate.of(2024, 7, 28)))
                 .thenReturn(mockSchedules);

         ResponseEntity<ResponseObject> response = controller.getUserSchedule(
                 LocalDate.of(2024, 7, 22), LocalDate.of(2024, 7, 28));

         assertEquals(200, response.getBody().getStatusCode());
         assertEquals(mockSchedules, response.getBody().getData());
     }

     @Test
     void getAllSchedules_shouldReturnSuccess() {
         List<EmployeeScheduleResponse> mockSchedules = List.of(new EmployeeScheduleResponse());
         when(employeeScheduleService.getAllSchedulesForAllEmployees(
                 LocalDate.of(2024, 7, 22), LocalDate.of(2024, 7, 28)))
                 .thenReturn(mockSchedules);

         ResponseEntity<ResponseObject> response = controller.getAllSchedules(
                 LocalDate.of(2024, 7, 22), LocalDate.of(2024, 7, 28));

         assertEquals(200, response.getBody().getStatusCode());
         assertEquals(mockSchedules, response.getBody().getData());
     }

     @Test
     void getNextWeekShifts_shouldReturnSuccess() {
         List<ShiftInfoResponse> shiftList = List.of(new ShiftInfoResponse());
         when(employeeScheduleService.getNextWeekShiftsInfo()).thenReturn(shiftList);

         ResponseEntity<ResponseObject> response = controller.getNextWeekShifts();

         assertEquals(200, response.getBody().getStatusCode());
         assertEquals("Lịch ca làm việc tuần sau (từ thứ 2 đến chủ nhật)", response.getBody().getMessage());
         assertEquals(shiftList, response.getBody().getData());
     }

     @Test
     void registerAvailability_shouldReturnSuccess() {
         ShiftAvailabilityRequest request = new ShiftAvailabilityRequest();
         List<ShiftRegisterResult> resultList = List.of(new ShiftRegisterResult());
         when(employeeScheduleService.registerAvailability(request)).thenReturn(resultList);

         ResponseEntity<List<ShiftRegisterResult>> response = controller.registerAvailability(request);

         assertEquals(resultList, response.getBody());
     }
 }
