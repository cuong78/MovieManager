package com.group5.movietheater.serviceimpl;

import static java.util.stream.Collectors.toMap;
import static java.util.stream.Collectors.toSet;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.group5.movietheater.entity.EmployeeAvailability;
import com.group5.movietheater.entity.EmployeeSchedule;
import com.group5.movietheater.entity.Salary;
import com.group5.movietheater.entity.User;
import com.group5.movietheater.entity.Schedule;
import com.group5.movietheater.repository.EmployeeAvailabilityRepository;
import com.group5.movietheater.repository.EmployeeScheduleRepository;
import com.group5.movietheater.repository.ScheduleRepository;
import com.group5.movietheater.repository.UserRepository;
import com.group5.movietheater.repository.SalaryRepository;
import jakarta.transaction.Transactional;

import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.group5.movietheater.constant.PredefinedRole;
import com.group5.movietheater.dto.request.ShiftAvailabilityRequest;
import com.group5.movietheater.dto.response.EmployeeScheduleResponse;
import com.group5.movietheater.dto.response.SalaryResponse;
import com.group5.movietheater.dto.response.ShiftInfoResponse;
import com.group5.movietheater.dto.response.ShiftRegisterResult;

import com.group5.movietheater.service.EmailService;
import com.group5.movietheater.service.EmployeeScheduleService;

import lombok.RequiredArgsConstructor;

@EnableScheduling
@Service
@RequiredArgsConstructor
public class EmployeeScheduleServiceImpl implements EmployeeScheduleService {

    // Constants to avoid literals in conditions and duplicates
    private static final int MIN_EMPLOYEES_PER_SHIFT = 5;
    private static final int MAX_EMPLOYEES_PER_SHIFT = 5;
    private static final double HOURLY_RATE = 30000;
    private static final int MAX_SHIFTS_PER_DAY = 2;
    private static final int SHIFT_DURATION_HOURS = 4;
    private static final int FIRST_SHIFT_START_HOUR = 7;
    private static final int JANUARY = 1;
    private static final int DECEMBER = 12;
    private static final int FIRST_SHIFT = 1;
    private static final int LAST_SHIFT = 4;
    private static final int DAYS_IN_WEEK = 7;
    private static final String EMPLOYEE_NOT_FOUND_MESSAGE = "Employee not found!";

    // String constants to avoid duplicate literals
    private static final String SHIFT_PREFIX = "Ca ";

    private static final List<Integer> VALID_SHIFTS = List.of(1, 2, 3, 4);

    private final EmployeeScheduleRepository employeeScheduleRepository;
    private final ScheduleRepository scheduleRepository;
    private final UserRepository userRepository;
    private final EmployeeAvailabilityRepository availabilityRepository;
    private final EmailService emailService;
    private final SalaryRepository salaryRepository;

    @Override
    public List<SalaryResponse> calculateSalaries(int year, int month) {
        // Xác định ngày đầu và cuối tháng
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        // Lấy danh sách nhân viên
        List<User> employees = userRepository.findAll().stream()
                .filter(u ->
                        u.getRoles().stream().anyMatch(role -> PredefinedRole.EMPLOYEE_ROLE.equals(role.getName())))
                .collect(Collectors.toList());

        List<SalaryResponse> salaries = new ArrayList<>();

        for (User employee : employees) {
            // Lấy lịch làm việc trong tháng
            List<EmployeeSchedule> schedules =
                    employeeScheduleRepository.findByUserAndWorkDateBetween(employee, startDate, endDate);

            // Tính tổng số ca và giờ
            int totalShifts = schedules.size();
            double totalHours = totalShifts * SHIFT_DURATION_HOURS; // Mỗi ca 4 tiếng

            double salary = totalHours * HOURLY_RATE;

            salaries.add(SalaryResponse.builder()
                    .employeeId(employee.getUserId().toString())
                    .fullName(employee.getFullName())
                    .totalShifts(totalShifts)
                    .totalHours(totalHours)
                    .salary(salary)
                    .build());
        }

        return salaries;
    }

    @Override
    public BigDecimal calculateTotalSalaryForMonth(int year, int month) {
        List<SalaryResponse> salaries = calculateSalaries(year, month);
        return salaries.stream()
                .map(sr -> BigDecimal.valueOf(sr.getSalary()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public BigDecimal calculateTotalSalaryForDateRange(LocalDate startDate, LocalDate endDate) {
        // Lấy danh sách nhân viên
        List<User> employees = userRepository.findAll().stream()
                .filter(u ->
                        u.getRoles().stream().anyMatch(role -> PredefinedRole.EMPLOYEE_ROLE.equals(role.getName())))
                .collect(Collectors.toList());

        BigDecimal totalSalary = BigDecimal.ZERO;

        for (User employee : employees) {
            // Lấy lịch làm việc trong khoảng thời gian
            List<EmployeeSchedule> schedules =
                    employeeScheduleRepository.findByUserAndWorkDateBetween(employee, startDate, endDate);

            // Tính tổng số ca và giờ
            int totalShifts = schedules.size();
            double totalHours = totalShifts * SHIFT_DURATION_HOURS; // Mỗi ca 4 tiếng

            // Tính lương
            double salary = totalHours * HOURLY_RATE;

            totalSalary = totalSalary.add(BigDecimal.valueOf(salary));
        }

        return totalSalary;
    }

    // Fix: Add @Override annotation
    @Override
    @Transactional
    @Scheduled(cron = "0 0 0 1 * ?") // Chạy vào 00:00 ngày đầu tháng
    public void calculateAndSaveMonthlySalaries() {
        LocalDate now = LocalDate.now();
        int year = now.getYear();
        int month = now.getMonthValue();

        // Fix: Use constants instead of literals
        if (month == JANUARY) {
            year--;
            month = DECEMBER;
        } else {
            month--;
        }

        List<SalaryResponse> salaries = calculateSalaries(year, month);

        for (SalaryResponse salaryResponse : salaries) {
            User employee = userRepository
                    .findById(Long.parseLong(salaryResponse.getEmployeeId()))
                    .orElseThrow(() -> createEmployeeNotFoundException());

            // Fix: Use helper method to avoid object instantiation in loops
            Salary salary = createSalary(employee, year, month, salaryResponse);
            salaryRepository.save(salary);
        }
    }

    // Helper method to avoid object instantiation in loops
    private Salary createSalary(User employee, int year, int month, SalaryResponse salaryResponse) {
        return Salary.builder()
                .employee(employee)
                .year(year)
                .month(month)
                .totalShifts(salaryResponse.getTotalShifts())
                .totalHours(salaryResponse.getTotalHours())
                .amount(salaryResponse.getSalary())
                .build();
    }

    // Helper method to create exception without instantiating in loop
    private RuntimeException createEmployeeNotFoundException() {
        return new RuntimeException(EMPLOYEE_NOT_FOUND_MESSAGE);
    }

    @Override
    public List<ShiftRegisterResult> registerAvailability(ShiftAvailabilityRequest request) {
        User user = getCurrentUser();
        LocalDate date = request.getWorkDate();
        List<Integer> shifts = request.getAvailableShiftNumbers();

        // 1. Kiểm tra xem nhân viên đã đăng ký bao nhiêu ca trong ngày
        List<EmployeeSchedule> existingSchedules = employeeScheduleRepository.findByUserAndWorkDate(user, date);
        if (existingSchedules.size() >= MAX_SHIFTS_PER_DAY) {
            throw new RuntimeException("Bạn đã đăng ký đủ 2 ca cho ngày này.");
        }

        // 2. Validate ca
        List<ShiftRegisterResult> invalid = shifts.stream()
                .filter(s -> !VALID_SHIFTS.contains(s))
                .map(s -> new ShiftRegisterResult(s, "FAILED", "Ca không hợp lệ"))
                .toList();
        if (!invalid.isEmpty()) return invalid;

        // 3. Lưu thông tin rảnh
        // Nếu đã có thông tin rảnh cho ngày này, cập nhật thêm ca mới
        if (availabilityRepository.existsByUserUserIdAndDate(user.getUserId(), date)) {
            // Lấy thông tin rảnh hiện tại
            List<EmployeeAvailability> existingAvailabilities =
                    availabilityRepository.findByUserAndDateBetween(user, date, date);
            if (!existingAvailabilities.isEmpty()) {
                EmployeeAvailability existingAvailability = existingAvailabilities.get(0);
                List<Integer> updatedShifts = new ArrayList<>(existingAvailability.getAvailableShift());
                // Thêm các ca mới vào danh sách
                for (Integer shift : shifts) {
                    if (!updatedShifts.contains(shift)) {
                        updatedShifts.add(shift);
                    }
                }
                existingAvailability.setAvailableShift(updatedShifts);
                availabilityRepository.save(existingAvailability);
            }
        } else {
            // Tạo mới thông tin rảnh
            availabilityRepository.save(EmployeeAvailability.builder()
                    .user(user)
                    .date(date)
                    .availableShift(shifts)
                    .build());
        }

        // 4. Xử lý từng ca
        return shifts.stream().map(shift -> handleOneShift(shift, user, date)).toList();
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository
                .findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user: " + username));
    }

    private ShiftRegisterResult handleOneShift(int shift, User user, LocalDate date) {
        LocalDateTime start = date.atTime(
                FIRST_SHIFT_START_HOUR + (shift - 1) * SHIFT_DURATION_HOURS, 0);

        // Fix: Use constant for string literal
        Schedule sched = scheduleRepository
                .findByNameAndStartTime(SHIFT_PREFIX + shift, start)
                .orElseGet(() -> scheduleRepository.save(Schedule.builder()
                        .name(SHIFT_PREFIX + shift)
                        .startTime(start)
                        .endTime(start.plusHours(SHIFT_DURATION_HOURS))
                        .build()));

        List<EmployeeSchedule> assigned = employeeScheduleRepository.findByScheduleAndWorkDate(sched, date);

        // Nếu đã có đủ 5 người
        if (assigned.size() >= MAX_EMPLOYEES_PER_SHIFT) {
            return new ShiftRegisterResult(shift, "REJECTED", "Ca làm việc đã đủ 5 thành viên");
        }

        saveSchedule(user, sched, date);
        return new ShiftRegisterResult(shift, "SUCCESS", "Đăng ký ca thành công");
    }

    private void saveSchedule(User user, Schedule sched, LocalDate date) {
        employeeScheduleRepository.save(EmployeeSchedule.builder()
                .user(user)
                .schedule(sched)
                .workDate(date)
                .build());
    }

    public ShiftRegisterResult attemptReplace(
            int shift, User user, LocalDate date, List<EmployeeSchedule> assigned, Schedule sched) {
        // Tính số ca tuần trước
        Map<User, Long> counts = Stream.concat(
                        Stream.of(user), assigned.stream().map(EmployeeSchedule::getUser))
                .distinct()
                .collect(toMap(u -> u, this::countShiftsLastWeek));

        long userCount = counts.get(user);
        long minOther = counts.entrySet().stream()
                .filter(e -> !e.getKey().equals(user))
                .map(Map.Entry::getValue)
                .min(Long::compare)
                .orElse(userCount);

        if (userCount >= minOther) {
            return new ShiftRegisterResult(shift, "REJECTED", "Ca làm này đã đủ người");
        }

        // Chọn người có số ca cao nhất để thay thế
        User toReplace = assigned.stream()
                .map(EmployeeSchedule::getUser)
                .max(Comparator.comparing(counts::get))
                .orElseThrow();

        assigned.stream()
                .filter(es -> es.getUser().equals(toReplace))
                .findFirst()
                .ifPresent(employeeScheduleRepository::delete);

        saveSchedule(user, sched, date);
        return new ShiftRegisterResult(shift, "SUCCESS", "Thay thế người có số ca nhiều hơn");
    }

    @Override
    public Long countShiftsLastWeek(User user) {
        LocalDate today = LocalDate.now();
        // Lấy ngày đầu tuần trước (Thứ 2 tuần trước)
        LocalDate startOfLastWeek = today.minusWeeks(1).with(DayOfWeek.MONDAY);
        // Lấy ngày cuối tuần trước (Chủ nhật)
        LocalDate endOfLastWeek = startOfLastWeek.plusDays(6);

        return (long) employeeScheduleRepository
                .findByUserAndWorkDateBetween(user, startOfLastWeek, endOfLastWeek)
                .size();
    }

    @Scheduled(cron = "0 1 0 ? * SAT") // Vào lúc 00:01 mỗi thứ 7
    @Transactional
    @Override
    public void autoAssignEmployees() {
        // Lấy ngày thứ 2 tuần sau
        LocalDate nextMonday = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        // Lấy danh sách nhân viên (có role EMPLOYEE)
        List<User> employees = userRepository.findAll().stream()
                .filter(u -> u.getRoles().stream()
                        // Fix: Position literal first in comparison
                        .anyMatch(role -> PredefinedRole.EMPLOYEE_ROLE.equals(role.getName())))
                .collect(Collectors.toList());

        // Xử lý phân ca cho từng ngày trong tuần tiếp theo (từ thứ 2 đến chủ nhật)
        // Fix: Use constant instead of literal
        IntStream.range(0, DAYS_IN_WEEK).mapToObj(nextMonday::plusDays).forEach(date -> {
            List<User> shuffledEmployees = new ArrayList<>(employees); // Tạo bản sao danh sách nhân viên
            Collections.shuffle(shuffledEmployees); // Xáo trộn danh sách
            assignForDate(date, shuffledEmployees); // Phân công theo danh sách đã xáo trộn
        });
    }

    private void assignForDate(LocalDate date, List<User> employees) {
        // 1. Tạo danh sách 4 ca làm việc cho ngày đó (1 ngày có 4 ca, mỗi ca 2 nhân viên)
        Map<Integer, Schedule> shiftMap = IntStream.rangeClosed(FIRST_SHIFT, LAST_SHIFT)
                .boxed()
                .collect(toMap(i -> i, i -> findOrCreateSchedule(i, date)));

        // 2. Lấy danh sách các nhân viên đã được gán ca trước đó
        Map<Integer, List<User>> assigned = initializeEmptyAssignments();
        List<EmployeeSchedule> existing = employeeScheduleRepository.findByWorkDate(date);

        for (EmployeeSchedule es : existing) {
            int shiftIdx = Integer.parseInt(es.getSchedule().getName().split(" ")[1]);
            assigned.get(shiftIdx).add(es.getUser());
        }

        // 3. Mapping: userId → ca rảnh đã đăng ký (nếu có)
        Map<Long, List<Integer>> userAvailabilityMap = availabilityRepository.findByDate(date).stream()
                .collect(toMap(a -> a.getUser().getUserId(), EmployeeAvailability::getAvailableShift));

        // 4. Danh sách nhân viên chưa được gán ca hôm đó
        Set<Long> busyIds =
                existing.stream().map(es -> es.getUser().getUserId()).collect(toSet());

        List<User> employeesWithAvailability = employees.stream()
                .filter(u -> !busyIds.contains(u.getUserId()))
                .filter(u -> userAvailabilityMap.containsKey(u.getUserId()))
                .toList();

        List<User> employeesWithoutAvailability = employees.stream()
                .filter(u -> !busyIds.contains(u.getUserId()))
                .filter(u -> !userAvailabilityMap.containsKey(u.getUserId()))
                .toList();

        // 5. Gán ca cho nhân viên đã đăng ký ca
        for (User employee : employeesWithAvailability) {
            List<Integer> availableShifts = userAvailabilityMap.get(employee.getUserId());

            // Đếm số ca đã được gán cho nhân viên này
            int assignedShifts = 0;
            for (Integer shift : availableShifts) {
                // Chỉ gán tối đa 2 ca cho mỗi nhân viên
                if (assignedShifts >= MAX_SHIFTS_PER_DAY) break;

                if (tryAssignOrReplace(employee, shift, date, shiftMap, assigned)) {
                    assignedShifts++;
                }
            }
        }

        // 6. Gán ca cho nhân viên chưa đăng ký ca
        for (User employee : employeesWithoutAvailability) {
            int assignedShifts = (int) existing.stream()
                    .filter(es -> es.getUser().equals(employee))
                    .count();

            // Fix: Use constant instead of literal
            if (assignedShifts >= MAX_SHIFTS_PER_DAY) continue;

            for (Integer shift : shiftMap.keySet()) {
                List<User> currentAssigned = assigned.get(shift);

                // Kiểm tra nếu ca chưa đủ MIN_EMPLOYEES_PER_SHIFT
                if (currentAssigned.size() < MIN_EMPLOYEES_PER_SHIFT) {
                    saveEmployeeSchedule(employee, shiftMap.get(shift), date);
                    currentAssigned.add(employee);
                    assignedShifts++;

                    // Fix: Use constant instead of literal
                    if (assignedShifts >= MAX_SHIFTS_PER_DAY) break;
                }
            }
        }
    }

    private boolean tryAssignOrReplace(
            User employee,
            int shift,
            LocalDate date,
            Map<Integer, Schedule> shiftMap,
            Map<Integer, List<User>> assignedMap) {
        Schedule schedule = shiftMap.get(shift);
        List<User> currentAssigned = assignedMap.get(shift);

        // Kiểm tra xem nhân viên đã được gán bao nhiêu ca trong ngày này
        List<EmployeeSchedule> existingSchedules = employeeScheduleRepository.findByUserAndWorkDate(employee, date);
        if (existingSchedules.size() >= MAX_SHIFTS_PER_DAY) {
            return false;
        }

        // Nếu ca còn trống
        if (currentAssigned.size() < MAX_EMPLOYEES_PER_SHIFT) {
            saveEmployeeSchedule(employee, schedule, date);
            currentAssigned.add(employee);
            return true;
        }

        // Nếu ca đủ người → thử thay người có nhiều ca hơn tuần trước
        Map<User, Long> shiftCounts = Stream.concat(currentAssigned.stream(), Stream.of(employee))
                .distinct()
                .collect(toMap(u -> u, this::countShiftsLastWeek));

        long newUserCount = shiftCounts.get(employee);
        Optional<User> replaceCandidate = currentAssigned.stream()
                .filter(u -> shiftCounts.get(u) > newUserCount)
                .max(Comparator.comparing(shiftCounts::get));

        if (replaceCandidate.isPresent()) {
            // Xóa người có nhiều ca hơn và thêm người mới
            employeeScheduleRepository.delete(
                    employeeScheduleRepository.findByScheduleAndWorkDate(schedule, date).stream()
                            .filter(es -> es.getUser().equals(replaceCandidate.get()))
                            .findFirst()
                            .orElseThrow());

            saveEmployeeSchedule(employee, schedule, date);
            currentAssigned.remove(replaceCandidate.get());
            currentAssigned.add(employee);
            return true;
        }

        return false;
    }

    private Schedule findOrCreateSchedule(int shift, LocalDate date) {
        LocalDateTime start = date.atTime(FIRST_SHIFT_START_HOUR + (shift - 1) * SHIFT_DURATION_HOURS, 0);
        return scheduleRepository
                .findByNameAndStartTime(SHIFT_PREFIX + shift, start)
                .orElseGet(() -> scheduleRepository.save(Schedule.builder()
                        .name(SHIFT_PREFIX + shift)
                        .startTime(start)
                        .endTime(start.plusHours(SHIFT_DURATION_HOURS))
                        .build()));
    }

    private Map<Integer, List<User>> initializeEmptyAssignments() {
        return IntStream.rangeClosed(FIRST_SHIFT, LAST_SHIFT).boxed()
                .collect(toMap(i -> i, i -> new ArrayList<>()));
    }

    private void saveEmployeeSchedule(User user, Schedule schedule, LocalDate date) {
        employeeScheduleRepository.save(EmployeeSchedule.builder()
                .user(user)
                .schedule(schedule)
                .workDate(date)
                .build());
    }

    @Override
    public List<EmployeeScheduleResponse> getSchedulesForUser(String username, LocalDate start, LocalDate end) {
        User user = userRepository.findByUsername(username).orElseThrow();
        List<EmployeeSchedule> schedules = employeeScheduleRepository.findByUserAndWorkDateBetween(user, start, end);

        return schedules.stream()
                .map(es -> EmployeeScheduleResponse.builder()
                        .username(es.getUser().getUsername())
                        .fullName(es.getUser().getFullName())
                        .scheduleId(es.getSchedule().getScheduleId())
                        .shiftName(es.getSchedule().getName())
                        .startTime(es.getSchedule().getStartTime())
                        .endTime(es.getSchedule().getEndTime())
                        .workDate(es.getWorkDate())
                        .build())
                .collect(Collectors.toList());
    }

    @Scheduled(cron = "0 59 23 ? * FRI") // 23:59 tối thứ 6 hàng tuần
    @Transactional
    @Override
    public void sendReminderEmailIfNotRegistered() {
        LocalDate today = LocalDate.now();
        LocalDate nextSunday = today.with(TemporalAdjusters.next(DayOfWeek.SUNDAY));
        LocalDate nextSaturday = nextSunday.plusDays(6); // Tuần tiếp theo

        // Lấy toàn bộ nhân viên
        List<User> employees = userRepository.findAll().stream()
                .filter(u ->
                        u.getRoles().stream().anyMatch(role -> PredefinedRole.EMPLOYEE_ROLE.equals(role.getName())))
                .toList();

        for (User user : employees) {
            // Kiểm tra xem người này đã đăng ký ca nào trong tuần sau chưa
            boolean registered =
                    availabilityRepository.findByUserAndDateBetween(user, nextSunday, nextSaturday).stream()
                            .findAny()
                            .isPresent();

            if (!registered) {
                String message = "Xin chào " + user.getUserId() + user.getFullName()
                        + ",\n\nBạn chưa đăng ký ca làm cho tuần tới ("
                        + nextSunday + " - " + nextSaturday + ")."
                        + "\nHãy đăng kí sớm để được phân công vào lịch làm việc phù hợp!.";

                emailService.sendEmail(user.getEmail(), "Cảnh báo chưa đăng ký ca rảnh", message);
            }
        }
    }

    @Override
    public List<EmployeeScheduleResponse> getAllSchedulesForAllEmployees(LocalDate start, LocalDate end) {
        List<EmployeeSchedule> schedules = employeeScheduleRepository.findByWorkDateBetween(start, end);

        return schedules.stream()
                .map(es -> EmployeeScheduleResponse.builder()
                        .username(es.getUser().getUsername())
                        .fullName(es.getUser().getFullName())
                        .scheduleId(es.getSchedule().getScheduleId())
                        .shiftName(es.getSchedule().getName())
                        .startTime(es.getSchedule().getStartTime())
                        .endTime(es.getSchedule().getEndTime())
                        .workDate(es.getWorkDate())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public List<ShiftInfoResponse> getNextWeekShiftsInfo() {
        LocalDate today = LocalDate.now();
        // Lấy ngày thứ 2 tuần sau
        LocalDate nextMonday = today.with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        // Lấy tất cả các ca làm việc trong tuần tới (từ thứ 2 đến chủ nhật)
        List<Schedule> allSchedules = new ArrayList<>();
        for (int i = 0; i <= 6; i++) {
            LocalDate date = nextMonday.plusDays(i);
            for (int shift = FIRST_SHIFT; shift <= LAST_SHIFT; shift++) {
                final int finalShift = shift;
                LocalDateTime startTime = date.atTime(FIRST_SHIFT_START_HOUR + (shift - 1) * SHIFT_DURATION_HOURS, 0);
                Schedule schedule = scheduleRepository
                        .findByNameAndStartTime(SHIFT_PREFIX + shift, startTime)
                        .orElseGet(() -> scheduleRepository.save(Schedule.builder()
                                .name(SHIFT_PREFIX + finalShift)
                                .startTime(startTime)
                                .endTime(startTime.plusHours(SHIFT_DURATION_HOURS))
                                .build()));
                allSchedules.add(schedule);
            }
        }

        List<ShiftInfoResponse> result = new ArrayList<>();

        // Xử lý từng ca làm việc
        for (Schedule schedule : allSchedules) {
            LocalDate workDate = schedule.getStartTime().toLocalDate();

            // Lấy danh sách nhân viên đã đăng ký ca này
            List<EmployeeSchedule> registeredEmployees =
                    employeeScheduleRepository.findByScheduleAndWorkDate(schedule, workDate);

            // Kiểm tra xem ca đã đầy chưa
            boolean isFull = registeredEmployees.size() >= MAX_EMPLOYEES_PER_SHIFT;
            String status =
                    isFull ? "Full" : "Còn trống " + (MAX_EMPLOYEES_PER_SHIFT - registeredEmployees.size()) + " vị trí";

            // Tạo đối tượng ShiftInfoResponse
            ShiftInfoResponse shiftInfo = ShiftInfoResponse.builder()
                    .scheduleId(schedule.getScheduleId())
                    .shiftName(schedule.getName())
                    .startTime(schedule.getStartTime())
                    .endTime(schedule.getEndTime())
                    .workDate(workDate)
                    .registeredEmployees(registeredEmployees.size())
                    .isFull(isFull)
                    .status(status)
                    .build();

            result.add(shiftInfo);
        }

        return result;
    }
}