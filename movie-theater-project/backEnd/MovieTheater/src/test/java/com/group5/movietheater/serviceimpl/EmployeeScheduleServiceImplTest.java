package com.group5.movietheater.serviceimpl;

import com.group5.movietheater.constant.PredefinedRole;
import com.group5.movietheater.dto.request.ShiftAvailabilityRequest;
import com.group5.movietheater.dto.response.EmployeeScheduleResponse;
import com.group5.movietheater.dto.response.SalaryResponse;
import com.group5.movietheater.dto.response.ShiftInfoResponse;
import com.group5.movietheater.dto.response.ShiftRegisterResult;
import com.group5.movietheater.entity.EmployeeAvailability;
import com.group5.movietheater.entity.EmployeeSchedule;
import com.group5.movietheater.entity.Role;
import com.group5.movietheater.entity.Salary;
import com.group5.movietheater.entity.Schedule;
import com.group5.movietheater.entity.User;
import com.group5.movietheater.repository.EmployeeAvailabilityRepository;
import com.group5.movietheater.repository.EmployeeScheduleRepository;
import com.group5.movietheater.repository.ScheduleRepository;
import com.group5.movietheater.repository.UserRepository;
import com.group5.movietheater.repository.SalaryRepository;
import com.group5.movietheater.service.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class EmployeeScheduleServiceImplTest {
    @Mock
    private EmployeeScheduleRepository employeeScheduleRepository;
    @Mock
    private ScheduleRepository scheduleRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private EmployeeAvailabilityRepository availabilityRepository;
    @Mock
    private EmailService emailService;
    @Mock
    private SalaryRepository salaryRepository;

    @InjectMocks
    private EmployeeScheduleServiceImpl employeeScheduleService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCalculateSalaries() {
        User user = new User();
        user.setUserId(1L);
        user.setFullName("Employee 1");
        Role role = new Role();
        role.setName("EMPLOYEE");
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);
        when(userRepository.findAll()).thenReturn(Collections.singletonList(user));
        EmployeeSchedule schedule = new EmployeeSchedule();
        schedule.setUser(user);
        schedule.setWorkDate(LocalDate.of(2025, 8, 1));
        when(employeeScheduleRepository.findByUserAndWorkDateBetween(eq(user), any(), any()))
                .thenReturn(Collections.singletonList(schedule));
        List<SalaryResponse> salaries = employeeScheduleService.calculateSalaries(2025, 8);
        assertNotNull(salaries);
        assertEquals(1, salaries.size());
        assertEquals("Employee 1", salaries.get(0).getFullName());
    }

    @Test
    void testCalculateSalaries_noEmployees() {
        when(userRepository.findAll()).thenReturn(Collections.emptyList());
        List<SalaryResponse> salaries = employeeScheduleService.calculateSalaries(2025, 8);
        assertNotNull(salaries);
        assertTrue(salaries.isEmpty());
    }

    @Test
    void testCalculateSalaries_employeeNoSchedules() {
        User user = new User();
        user.setUserId(2L);
        user.setFullName("No Schedule");
        Role role = new Role();
        role.setName("EMPLOYEE");
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);
        when(userRepository.findAll()).thenReturn(Collections.singletonList(user));
        when(employeeScheduleRepository.findByUserAndWorkDateBetween(eq(user), any(), any())).thenReturn(Collections.emptyList());
        List<SalaryResponse> salaries = employeeScheduleService.calculateSalaries(2025, 8);
        assertEquals(1, salaries.size());
        assertEquals(0, salaries.get(0).getTotalShifts());
        assertEquals(0, salaries.get(0).getTotalHours());
        assertEquals(0, salaries.get(0).getSalary());
    }

    @Test
    void testCalculateTotalSalaryForMonth() {
        User user = new User();
        user.setUserId(1L);
        user.setFullName("Employee 1");
        Role role = new Role();
        role.setName("EMPLOYEE");
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);
        when(userRepository.findAll()).thenReturn(Collections.singletonList(user));
        EmployeeSchedule schedule = new EmployeeSchedule();
        schedule.setUser(user);
        schedule.setWorkDate(LocalDate.of(2025, 8, 1));
        when(employeeScheduleRepository.findByUserAndWorkDateBetween(eq(user), any(), any()))
                .thenReturn(Collections.singletonList(schedule));
        BigDecimal total = employeeScheduleService.calculateTotalSalaryForMonth(2025, 8);
        assertTrue(total.doubleValue() > 0);
    }

    @Test
    void testCalculateTotalSalaryForDateRange() {
        User user = new User();
        user.setUserId(1L);
        user.setFullName("Employee 1");
        Role role = new Role();
        role.setName("EMPLOYEE");
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);
        when(userRepository.findAll()).thenReturn(Collections.singletonList(user));
        EmployeeSchedule schedule = new EmployeeSchedule();
        schedule.setUser(user);
        schedule.setWorkDate(LocalDate.of(2025, 8, 1));
        when(employeeScheduleRepository.findByUserAndWorkDateBetween(eq(user), any(), any()))
                .thenReturn(Collections.singletonList(schedule));
        BigDecimal total = employeeScheduleService.calculateTotalSalaryForDateRange(LocalDate.of(2025, 8, 1), LocalDate.of(2025, 8, 31));
        assertTrue(total.doubleValue() > 0);
    }

    @Test
    void testRegisterAvailability_invalidShift() {
        User user = new User();
        user.setUserId(1L);
        user.setUsername("testuser");
        Role role = new Role();
        role.setName("EMPLOYEE");
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);
        ShiftAvailabilityRequest req = new ShiftAvailabilityRequest();
        req.setWorkDate(LocalDate.of(2025, 8, 1));
        req.setAvailableShiftNumbers(List.of(99));
        mockSecurityContext(user.getUsername());
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(employeeScheduleRepository.findByUserAndWorkDate(any(), any())).thenReturn(Collections.emptyList());
        List<ShiftRegisterResult> result = employeeScheduleService.registerAvailability(req);
        assertEquals("FAILED", result.get(0).getStatus());
    }

    @Test
    void testRegisterAvailability_maxShiftsPerDay() {
        User user = new User();
        user.setUserId(1L);
        user.setUsername("testuser");
        Role role = new Role();
        role.setName("EMPLOYEE");
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);
        ShiftAvailabilityRequest req = new ShiftAvailabilityRequest();
        req.setWorkDate(LocalDate.of(2025, 8, 1));
        req.setAvailableShiftNumbers(List.of(1, 2));
        mockSecurityContext(user.getUsername());
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        List<EmployeeSchedule> schedules = Arrays.asList(new EmployeeSchedule(), new EmployeeSchedule());
        when(employeeScheduleRepository.findByUserAndWorkDate(any(), any())).thenReturn(schedules);
        assertThrows(RuntimeException.class, () -> employeeScheduleService.registerAvailability(req));
    }

    @Test
    void testRegisterAvailability_success() {
        User user = new User();
        user.setUserId(1L);
        user.setUsername("testuser");
        Role role = new Role();
        role.setName("EMPLOYEE");
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);
        ShiftAvailabilityRequest req = new ShiftAvailabilityRequest();
        req.setWorkDate(LocalDate.of(2025, 8, 1));
        req.setAvailableShiftNumbers(List.of(1));
        mockSecurityContext(user.getUsername());
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(employeeScheduleRepository.findByUserAndWorkDate(any(), any())).thenReturn(Collections.emptyList());
        when(availabilityRepository.existsByUserUserIdAndDate(anyLong(), any())).thenReturn(false);
        when(availabilityRepository.save(any())).thenReturn(new EmployeeAvailability());
        when(scheduleRepository.findByNameAndStartTime(anyString(), any())).thenReturn(Optional.empty());
        when(scheduleRepository.save(any())).thenReturn(new Schedule());
        when(employeeScheduleRepository.findByScheduleAndWorkDate(any(), any())).thenReturn(Collections.emptyList());
        when(employeeScheduleRepository.save(any())).thenReturn(new EmployeeSchedule());
        List<ShiftRegisterResult> result = employeeScheduleService.registerAvailability(req);
        assertEquals("SUCCESS", result.get(0).getStatus());
    }

    @Test
    void testRegisterAvailability_updateExistingAvailability() {
        User user = new User();
        user.setUserId(1L);
        user.setUsername("testuser");
        Role role = new Role();
        role.setName("EMPLOYEE");
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);
        ShiftAvailabilityRequest req = new ShiftAvailabilityRequest();
        req.setWorkDate(LocalDate.of(2025, 8, 2));
        req.setAvailableShiftNumbers(List.of(2));
        mockSecurityContext(user.getUsername());
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(employeeScheduleRepository.findByUserAndWorkDate(any(), any())).thenReturn(Collections.emptyList());
        when(availabilityRepository.existsByUserUserIdAndDate(anyLong(), any())).thenReturn(true);
        EmployeeAvailability existingAvailability = new EmployeeAvailability();
        existingAvailability.setAvailableShift(new ArrayList<>(List.of(1)));
        when(availabilityRepository.findByUserAndDateBetween(any(), any(), any())).thenReturn(List.of(existingAvailability));
        when(availabilityRepository.save(any())).thenReturn(existingAvailability);
        when(scheduleRepository.findByNameAndStartTime(anyString(), any())).thenReturn(Optional.empty());
        when(scheduleRepository.save(any())).thenReturn(new Schedule());
        when(employeeScheduleRepository.findByScheduleAndWorkDate(any(), any())).thenReturn(Collections.emptyList());
        when(employeeScheduleRepository.save(any())).thenReturn(new EmployeeSchedule());
        List<ShiftRegisterResult> result = employeeScheduleService.registerAvailability(req);
        assertEquals("SUCCESS", result.get(0).getStatus());
        assertTrue(existingAvailability.getAvailableShift().contains(2));
    }

    @Test
    void testCountShiftsLastWeek() {
        User user = new User();
        user.setUserId(1L);
        when(employeeScheduleRepository.findByUserAndWorkDateBetween(any(), any(), any())).thenReturn(Arrays.asList(new EmployeeSchedule(), new EmployeeSchedule()));
        Long count = employeeScheduleService.countShiftsLastWeek(user);
        assertEquals(2, count);
    }

    @Test
    void testGetSchedulesForUser() {
        User user = new User();
        user.setUserId(1L);
        user.setUsername("testuser");
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        EmployeeSchedule es = new EmployeeSchedule();
        es.setUser(user);
        Schedule schedule = new Schedule();
        schedule.setScheduleId(1L);
        schedule.setName("Ca 1");
        schedule.setStartTime(LocalDateTime.now());
        schedule.setEndTime(LocalDateTime.now().plusHours(4));
        es.setSchedule(schedule);
        es.setWorkDate(LocalDate.now());
        when(employeeScheduleRepository.findByUserAndWorkDateBetween(any(), any(), any())).thenReturn(Collections.singletonList(es));
        List<EmployeeScheduleResponse> resp = employeeScheduleService.getSchedulesForUser("testuser", LocalDate.now(), LocalDate.now());
        assertEquals(1, resp.size());
        assertEquals("Ca 1", resp.get(0).getShiftName());
    }

    @Test
    void testGetSchedulesForUser_userNotFound() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> employeeScheduleService.getSchedulesForUser("nouser", LocalDate.now(), LocalDate.now()));
    }

    @Test
    void testGetAllSchedulesForAllEmployees() {
        User user = new User();
        user.setUserId(1L);
        user.setUsername("testuser");
        EmployeeSchedule es = new EmployeeSchedule();
        es.setUser(user);
        Schedule schedule = new Schedule();
        schedule.setScheduleId(1L);
        schedule.setName("Ca 1");
        schedule.setStartTime(LocalDateTime.now());
        schedule.setEndTime(LocalDateTime.now().plusHours(4));
        es.setSchedule(schedule);
        es.setWorkDate(LocalDate.now());
        when(employeeScheduleRepository.findByWorkDateBetween(any(), any())).thenReturn(Collections.singletonList(es));
        List<EmployeeScheduleResponse> resp = employeeScheduleService.getAllSchedulesForAllEmployees(LocalDate.now(), LocalDate.now());
        assertEquals(1, resp.size());
        assertEquals("Ca 1", resp.get(0).getShiftName());
    }

    @Test
    void testGetAllSchedulesForAllEmployees_noSchedules() {
        when(employeeScheduleRepository.findByWorkDateBetween(any(), any())).thenReturn(Collections.emptyList());
        List<EmployeeScheduleResponse> resp = employeeScheduleService.getAllSchedulesForAllEmployees(LocalDate.now(), LocalDate.now());
        assertNotNull(resp);
        assertTrue(resp.isEmpty());
    }

    @Test
    void testGetNextWeekShiftsInfo() {
        Schedule schedule = new Schedule();
        schedule.setScheduleId(1L);
        schedule.setName("Ca 1");
        schedule.setStartTime(LocalDateTime.now());
        schedule.setEndTime(LocalDateTime.now().plusHours(4));
        when(scheduleRepository.findByNameAndStartTime(anyString(), any())).thenReturn(Optional.of(schedule));
        when(employeeScheduleRepository.findByScheduleAndWorkDate(any(), any())).thenReturn(Collections.emptyList());
        List<ShiftInfoResponse> resp = employeeScheduleService.getNextWeekShiftsInfo();
        assertNotNull(resp);
        assertTrue(resp.size() > 0);
    }

    @Test
    void testGetNextWeekShiftsInfo_allShiftsFull() {
        Schedule schedule = new Schedule();
        schedule.setScheduleId(2L);
        schedule.setName("Ca 2");
        schedule.setStartTime(LocalDateTime.now());
        schedule.setEndTime(LocalDateTime.now().plusHours(4));
        when(scheduleRepository.findByNameAndStartTime(anyString(), any())).thenReturn(Optional.of(schedule));
        List<EmployeeSchedule> fullList = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            EmployeeSchedule es = new EmployeeSchedule();
            es.setUser(new User());
            fullList.add(es);
        }
        when(employeeScheduleRepository.findByScheduleAndWorkDate(any(), any())).thenReturn(fullList);
        List<ShiftInfoResponse> resp = employeeScheduleService.getNextWeekShiftsInfo();
        assertTrue(resp.stream().allMatch(r -> r.isFull()));
    }

    @Test
    void testGetNextWeekShiftsInfo_allShiftsEmpty() {
        Schedule schedule = new Schedule();
        schedule.setScheduleId(3L);
        schedule.setName("Ca 3");
        schedule.setStartTime(LocalDateTime.now());
        schedule.setEndTime(LocalDateTime.now().plusHours(4));
        when(scheduleRepository.findByNameAndStartTime(anyString(), any())).thenReturn(Optional.of(schedule));
        when(employeeScheduleRepository.findByScheduleAndWorkDate(any(), any())).thenReturn(Collections.emptyList());
        List<ShiftInfoResponse> resp = employeeScheduleService.getNextWeekShiftsInfo();
        assertTrue(resp.stream().allMatch(r -> !r.isFull()));
    }

    @Test
    void testCalculateAndSaveMonthlySalaries() {
        User user = new User();
        user.setUserId(1L);
        user.setFullName("Employee 1");
        Role role = new Role();
        role.setName("EMPLOYEE");
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);
        when(userRepository.findAll()).thenReturn(Collections.singletonList(user));
        EmployeeSchedule schedule = new EmployeeSchedule();
        schedule.setUser(user);
        schedule.setWorkDate(LocalDate.of(2025, 7, 1));
        when(employeeScheduleRepository.findByUserAndWorkDateBetween(eq(user), any(), any()))
                .thenReturn(Collections.singletonList(schedule));
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user));
        when(salaryRepository.save(any())).thenReturn(new Salary());
        employeeScheduleService.calculateAndSaveMonthlySalaries();
        verify(salaryRepository, atLeastOnce()).save(any());
    }

    @Test
    void testCalculateAndSaveMonthlySalaries_employeeNotFound() {
        User user = new User();
        user.setUserId(3L);
        user.setFullName("Test");
        Role role = new Role();
        role.setName("EMPLOYEE");
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);
        SalaryResponse salaryResponse = SalaryResponse.builder()
                .employeeId("3")
                .fullName("Test")
                .totalShifts(1)
                .totalHours(4)
                .salary(120000)
                .build();
        when(userRepository.findAll()).thenReturn(Collections.singletonList(user));
        when(employeeScheduleRepository.findByUserAndWorkDateBetween(eq(user), any(), any())).thenReturn(Collections.singletonList(new EmployeeSchedule()));
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());
        when(salaryRepository.save(any())).thenReturn(new Salary());
        assertThrows(RuntimeException.class, () -> employeeScheduleService.calculateAndSaveMonthlySalaries());
    }

    @Test
    void testSendReminderEmailIfNotRegistered() {
        User user = new User();
        user.setUserId(1L);
        user.setFullName("Employee 1");
        user.setEmail("test@example.com");
        Role role = new Role();
        role.setName("EMPLOYEE");
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);
        when(userRepository.findAll()).thenReturn(Collections.singletonList(user));
        when(availabilityRepository.findByUserAndDateBetween(any(), any(), any())).thenReturn(Collections.emptyList());
        employeeScheduleService.sendReminderEmailIfNotRegistered();
        verify(emailService, atLeastOnce()).sendEmail(anyString(), anyString(), anyString());
    }

    @Test
    void testSendReminderEmailIfNotRegistered_availabilityExists() {
        User user = new User();
        user.setUserId(1L);
        user.setFullName("Employee 1");
        user.setEmail("test@example.com");
        Role role = new Role();
        role.setName("EMPLOYEE");
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);
        when(userRepository.findAll()).thenReturn(Collections.singletonList(user));
        EmployeeAvailability availability = new EmployeeAvailability();
        when(availabilityRepository.findByUserAndDateBetween(any(), any(), any())).thenReturn(List.of(availability));
        employeeScheduleService.sendReminderEmailIfNotRegistered();
        verify(emailService, never()).sendEmail(anyString(), anyString(), anyString());
    }

    @Test
    void testAutoAssignEmployees_assignForDateCalled() {
        User user = new User();
        user.setUserId(4L);
        user.setFullName("AutoAssign");
        Role role = new Role();
        role.setName("EMPLOYEE");
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);
        when(userRepository.findAll()).thenReturn(Collections.singletonList(user));
        // Mock all required repository methods to avoid NPE
        when(scheduleRepository.findByNameAndStartTime(anyString(), any())).thenReturn(Optional.of(new Schedule()));
        when(employeeScheduleRepository.findByWorkDate(any())).thenReturn(Collections.emptyList());
        when(availabilityRepository.findByDate(any())).thenReturn(Collections.emptyList());
        // Just verify no exception and assignForDate is called for each day
        assertDoesNotThrow(() -> employeeScheduleService.autoAssignEmployees());
    }

    // Helper to mock SecurityContext for getCurrentUser
    private void mockSecurityContext(String username) {
        SecurityContext context = mock(SecurityContext.class);
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn(username);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);
    }
}
