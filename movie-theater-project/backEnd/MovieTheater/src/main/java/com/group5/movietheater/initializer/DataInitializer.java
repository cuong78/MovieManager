package com.group5.movietheater.initializer;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.group5.movietheater.constant.PredefinedRole;
import com.group5.movietheater.entity.*;
import com.group5.movietheater.enums.*;
import com.group5.movietheater.repository.*;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CinemaRoomRepository cinemaRoomRepository;
    private final SeatRepository seatRepository;
    private final MovieRepository movieRepository;
    private final MovieGenreRepository movieGenreRepository;
    private final GenreRepository genreRepository;
    private final ActorRepository actorRepository;
    private final MovieActorRepository movieActorRepository;
    private final ShowtimeRepository showtimeRepository;
    private final PromotionRepository promotionRepository;
    private final ShowtimeDetailRepository showtimeDetailRepository;
    private final ShowTimeDetailSeatRepository showTimeDetailSeatRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final FoodItemRepository foodItemRepository;
    private final FoodComboRepository foodComboRepository;
    private final FoodComboItemRepository foodComboItemRepository;
    private final LoyaltyRepository loyaltyRepository;
    private final LoyaltyTierRepository loyaltyTierRepository;
    private final CustomerLoyaltyRepository customerLoyaltyRepository;
    private final CouponRepository couponRepository;
    private final BookingRepository bookingRepository;
    private final EmployeeScheduleRepository employeeScheduleRepository;
    private final ScheduleRepository scheduleRepository;
    Random random = new Random();

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (userRepository.count() > 0) {
            return;
        }

        // 1. First create permissions
        createPermissions();

        // 2. Then create roles with permissions
        createRoles();
        createLoyaltyProgram();

        // 3. Finally create users with roles
        createUsers();

        // Create cinema rooms and seats
        List<CinemaRoom> cinemaRooms = createCinemaRoomsAndSeats();

        // Create genres
        List<Genre> genres = createGenres();

        // Create actors
        List<Actor> actors = createActors();

        // Create movies
        List<Movie> movies = createMovies();

        // Link movies with genres and actors
        linkMoviesWithGenresAndActors(movies, genres, actors);

        // Create food items and combos
        createFoodItemsAndCombos();

        // Create promotions
        createPromotions();
        createCoupons();
        // Create showtimes and showtime details
        createShowtimesAndDetails(movies, cinemaRooms);

        // Create Booking
        createBookings();

        createEmployeeSchedulesForJune();
        createEmployeeSchedulesForThisWeek();
        createTransactionsForPaidBookings();
    }

    private void createTransactionsForPaidBookings() {
        List<Booking> paidBookings = bookingRepository.findByStatus(BookingStatus.PAID);
        Random random = new Random();

        for (Booking booking : paidBookings) {
            if (booking.getTickets() == null || booking.getTickets().isEmpty()) {
                continue;
            }

            // Get movie info from the first ticket
            Ticket firstTicket = booking.getTickets().get(0);
            Movie movie = firstTicket.getShowtimeDetail().getShowtime().getMovie();

            // Apply coupon/promotion randomly (50% chance)
            boolean applyDiscount = random.nextBoolean();
            Coupon coupon = null;
            Promotion promotion = null;

            if (applyDiscount) {
                if (random.nextBoolean() && !couponRepository.findAll().isEmpty()) {
                    coupon = couponRepository.findAll().get(random.nextInt(couponRepository.findAll().size()));
                    booking.setCoupon(coupon);
                } else if (!promotionRepository.findAll().isEmpty()) {
                    promotion = promotionRepository.findAll().get(random.nextInt(promotionRepository.findAll().size()));
                    booking.setPromotion(promotion);
                }
                bookingRepository.save(booking); // Update booking with discount
            }

            // Recalculate total price after applying discounts
            booking.setTotalPrice(calculateTotalPrice(booking));
            bookingRepository.save(booking);

            // Create transaction
            Transaction transaction = Transaction.builder()
                    .booking(booking)
                    .transactionDate(booking.getBookingDate().plusMinutes(5))
                    .type("PAYMENT")
                    .status("SUCCESS")
                    .movieName(movie.getTitle())
                    .movieId(movie.getMovieId())
                    .userId(booking.getUser().getUserId())
                    .amount(booking.getTotalPrice())
                    .build();

            transactionRepository.save(transaction);

            if (booking.getUser().getRoles().stream()
                    .anyMatch(role -> role.getName().equals(PredefinedRole.MEMBER_ROLE))) {

                // Get the active loyalty program
                Loyalty activeLoyalty = loyaltyRepository.findByStatus(LoyaltyProgramStatus.ACTIVE)
                        .orElseThrow(() -> new RuntimeException("No active loyalty program found"));

                // Get or create customer loyalty record
                CustomerLoyalty loyalty = customerLoyaltyRepository.findByUser(booking.getUser())
                        .orElseGet(() -> {
                            // Find the lowest tier (Bronze) from the active program
                            LoyaltyTier bronzeTier = loyaltyTierRepository.findByLoyaltyProgramAndRankLevel(activeLoyalty, 1)
                                    .orElseThrow(() -> new RuntimeException("Bronze tier not found in active program"));
                            return CustomerLoyalty.builder()
                                    .user(booking.getUser())
                                    .loyaltyPoints(0)
                                    .currentTier(bronzeTier)
                                    .currentPoints(0)
                                    .build();
                        });

                // Calculate points to add based on spending and program's conversion rate
                BigDecimal pointsPerVND = BigDecimal.valueOf(activeLoyalty.getPointsPerVND());
                int pointsToAdd = booking.getTotalPrice()
                        .multiply(pointsPerVND)
                        .divide(BigDecimal.valueOf(1000), 0, RoundingMode.DOWN)
                        .intValue();

                // Save previous points for history
                int previousPoints = loyalty.getLoyaltyPoints();
                int newPoints = previousPoints + pointsToAdd;

                // Update loyalty points
                loyalty.setLoyaltyPoints(newPoints);
                loyalty.setCurrentPoints(newPoints);

                // Check for tier upgrade
                List<LoyaltyTier> tiers = loyaltyTierRepository.findByLoyaltyProgramOrderByRankLevelAsc(activeLoyalty);
                LoyaltyTier highestQualifiedTier = loyalty.getCurrentTier();

                for (LoyaltyTier tier : tiers) {
                    if (newPoints >= tier.getThresholdPoints()) {
                        highestQualifiedTier = tier;
                    } else {
                        break; // Tiers are ordered by rank, so we can break once threshold isn't met
                    }
                }

                boolean tierChanged = !highestQualifiedTier.equals(loyalty.getCurrentTier());
                if (tierChanged) {
                    loyalty.setCurrentTier(highestQualifiedTier);
                }

                // Save the updated loyalty
                customerLoyaltyRepository.save(loyalty);

            }
        }
    }

    private void createPermissions() {
        List<Permission> permissions = Arrays.asList(
                // System permissions (should never be changed)
                new Permission("User Read", "USER_READ", "Read user information"),
                new Permission("User Write", "USER_WRITE", "Modify user information"),
                new Permission("Movie Management", "MOVIE_MANAGE", "Manage movies"),
                new Permission("Booking Management", "BOOKING_MANAGE", "Manage bookings"),
                new Permission("Role Management", "ROLE_MANAGE", "Manage roles"),
                new Permission("Report View", "REPORT_VIEW", "View reports"),

                // Cinema room permissions
                new Permission("Cinema Room Management", "CINEMAROOM_MANAGE", "Manage cinema rooms"),
                new Permission("Cinema Room Create", "CINEMAROOM_CREATE", "Create cinema rooms"),
                new Permission("Cinema Room Update", "CINEMAROOM_UPDATE", "Update cinema rooms"),
                new Permission("Cinema Room Delete", "CINEMAROOM_DELETE", "Delete cinema rooms"),

                // Other permissions
                new Permission("Coupon Management", "COUPON_MANAGE", "Manage coupons"),
                new Permission("Employee Management", "EMPLOYEE_MANAGE", "Manage employees"),
                new Permission("Employee Registration", "EMPLOYEE_REGISTER", "Register employees"),
                new Permission("Employee Scheduling", "EMPLOYEE_SCHEDULE", "Schedule employees"),
                new Permission("Food Management", "FOOD_MANAGE", "Manage food items"),
                new Permission("Loyalty Admin", "LOYALTYADMIN_MANAGE", "Admin manage loyalty"),
                new Permission("Loyalty Management", "LOYALTY_MANAGE", "Manage loyalty"),
                new Permission("Permission Management", "PERMISSION_MANAGE", "Manage permissions"),
                new Permission("Promotion Management", "PROMOTION_MANAGE", "Manage promotions"),
                new Permission("Showtime Management", "SHOWTIME_MANAGE", "Manage showtimes"),
                new Permission("User Management", "USER_MANAGE", "Manage users"),
                new Permission("Showtime Detail Management", "SHOWTIME_DETAIL_MANAGE", "Manage showtime details"),
                new Permission("Feedback Management", "FEEDBACK_MANAGE", "Manage feedback"),
                new Permission("Schedule Management", "SCHEDULE_MANAGE", "Manage schedules"),
                new Permission("Transaction Management", "TRANSACTION_MANAGE", "Manage transactions"),
                new Permission("My Transactions", "MY_TRANSACTION", "View my transactions"));

        permissionRepository.saveAll(permissions);
    }

    private void createRoles() {
        // Get all permissions
        Set<Permission> allPermissions = new HashSet<>(permissionRepository.findAll());

        // ADMIN_ROLE - has all permissions
        Role adminRole = Role.builder()
                .name(PredefinedRole.ADMIN_ROLE)
                .description("System Administrator with full access")
                .permissions(allPermissions)
                .build();



        // EMPLOYEE_ROLE - has specific permissions
        Set<String> employeePermissionCodes = Set.of(
                "BOOKING_MANAGE",
                "SCHEDULE_MANAGE",
                "EMPLOYEE_REGISTER",
                "EMPLOYEE_SCHEDULE",
                "FEEDBACK_MANAGE",
                "LOYALTY_MANAGE",
                "SHOWTIME_DETAIL_MANAGE",
                "PROMOTION_MANAGE");

        Role employeeRole = Role.builder()
                .name(PredefinedRole.EMPLOYEE_ROLE)
                .description("Cinema Staff with operational access")
                .permissions(allPermissions.stream()
                        .filter(p -> employeePermissionCodes.contains(p.getCode()))
                        .collect(Collectors.toSet()))
                .build();

        // MEMBER_ROLE - has basic permissions
        Set<String> memberPermissionCodes = Set.of(
                "USER_READ",
                "USER_WRITE",
                "FEEDBACK_MANAGE",
                "LOYALTY_MANAGE",
                "SHOWTIME_DETAIL_MANAGE",
                "MY_TRANSACTION");

        Role memberRole = Role.builder()
                .name(PredefinedRole.MEMBER_ROLE)
                .description("Registered member")
                .permissions(allPermissions.stream()
                        .filter(p -> memberPermissionCodes.contains(p.getCode()))
                        .collect(Collectors.toSet()))
                .build();

        roleRepository.saveAll(List.of(adminRole, employeeRole, memberRole));
    }

    private void createEmployeeSchedulesForJune() {
        // Lấy danh sách nhân viên
        List<User> employees = userRepository.findByRoles_Name(PredefinedRole.EMPLOYEE_ROLE);

        if (employees.isEmpty() || employeeScheduleRepository.count() > 0) {
            return;
        }

        // Tạo các ca làm việc mẫu cho tháng 6 (2025)
        int year = 2025;
        int month = 6;
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        // Tạo 4 ca mỗi ngày (7h-11h, 11h-15h, 15h-19h, 19h-23h)
        Map<Integer, Schedule> shiftMap = new HashMap<>();
        for (int day = 1; day <= endDate.getDayOfMonth(); day++) {
            LocalDate date = LocalDate.of(year, month, day);

            // Bỏ qua ngày nghỉ (Chủ nhật)
            if (date.getDayOfWeek() == DayOfWeek.SUNDAY) {
                continue;
            }

            for (int shift = 1; shift <= 4; shift++) {
                LocalDateTime startTime = date.atTime(7 + (shift - 1) * 4, 0);
                LocalDateTime endTime = startTime.plusHours(4);

                String shiftName = "Ca " + shift;
                Schedule schedule = scheduleRepository
                        .findByNameAndStartTime(shiftName, startTime)
                        .orElseGet(() -> scheduleRepository.save(Schedule.builder()
                                .name(shiftName)
                                .startTime(startTime)
                                .endTime(endTime)
                                .build()));
                shiftMap.put(shift, schedule);
            }

            // Phân công ca làm việc ngẫu nhiên cho nhân viên
            // Mỗi nhân viên làm từ 1-4 ca/ngày, tổng khoảng 20-25 ca/tháng
            Collections.shuffle(employees);

            for (User employee : employees) {
                // Kiểm tra xem nhân viên đã làm bao nhiêu ca trong tháng
                long shiftsThisMonth =
                        employeeScheduleRepository.countByUserAndWorkDateBetween(employee, startDate, endDate);

                // Nếu đã làm quá 25 ca thì bỏ qua
                if (shiftsThisMonth >= 25) {
                    continue;
                }

                // Số ca làm trong ngày (1-4)
                int shiftsPerDay = random.nextInt(4) + 1;

                for (int i = 0; i < shiftsPerDay; i++) {
                    int shiftNumber = random.nextInt(4) + 1;

                    // Đảm bảo không làm quá 4 ca/ngày
                    if (employeeScheduleRepository.countByUserAndWorkDate(employee, date) >= 4) {
                        break;
                    }

                    // Đảm bảo mỗi ca có 3-5 nhân viên
                    Schedule schedule = shiftMap.get(shiftNumber);
                    long employeeCount = employeeScheduleRepository.countByScheduleAndWorkDate(schedule, date);
                    if (employeeCount >= 5) {
                        continue;
                    }

                    EmployeeSchedule employeeSchedule = EmployeeSchedule.builder()
                            .user(employee)
                            .schedule(schedule)
                            .workDate(date)
                            .build();

                    employeeScheduleRepository.save(employeeSchedule);
                }
            }
        }
    }

    private void createEmployeeSchedulesForThisWeek() {
        List<User> employees = userRepository.findByRoles_Name(PredefinedRole.EMPLOYEE_ROLE);
        if (employees.isEmpty()) {
            System.out.println(" Không có nhân viên nào để tạo ca làm việc.");
            return;
        }

        final int SHIFTS_PER_DAY = 4;
        final int MAX_EMPLOYEES_PER_SHIFT = 5;
        final int MAX_SHIFTS_PER_EMPLOYEE_PER_DAY = 2;

        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusDays(6); // Chỉ tạo cho 7 ngày (tuần này)

        Map<String, Schedule> scheduleCache = new HashMap<>();
        Random random = new Random();

        for (LocalDate date = today; !date.isAfter(endDate); date = date.plusDays(1)) {
            // Tạo hoặc lấy 4 ca trong ngày
            Map<Integer, Schedule> shiftMap = new HashMap<>();
            for (int shift = 1; shift <= SHIFTS_PER_DAY; shift++) {
                final int shiftNumber = shift;
                LocalDateTime startTime = date.atTime(7 + (shift - 1) * 4, 0);
                LocalDateTime endTime = startTime.plusHours(4);
                String shiftKey = "Ca " + shift + " - " + startTime;

                Schedule schedule = scheduleCache.computeIfAbsent(shiftKey, key ->
                        scheduleRepository.findByNameAndStartTime("Ca " + shiftNumber, startTime)
                                .orElseGet(() -> scheduleRepository.save(
                                        Schedule.builder()
                                                .name("Ca " + shiftNumber)
                                                .startTime(startTime)
                                                .endTime(endTime)
                                                .build()
                                ))
                );
                shiftMap.put(shiftNumber, schedule);
            }

            // Shuffle lại danh sách nhân viên mỗi ngày
            Collections.shuffle(employees);
            Map<User, Integer> employeeShiftCount = new HashMap<>();

            // Gán ca cho từng ca trong ngày
            for (int shift = 1; shift <= SHIFTS_PER_DAY; shift++) {
                Schedule schedule = shiftMap.get(shift);
                int assigned = 0;

                for (User employee : employees) {
                    // Kiểm tra giới hạn
                    int shiftsToday = employeeShiftCount.getOrDefault(employee, 0);
                    if (shiftsToday >= MAX_SHIFTS_PER_EMPLOYEE_PER_DAY) continue;

                    // Kiểm tra số lượng người trong ca
                    long employeeCount = employeeScheduleRepository.countByScheduleAndWorkDate(schedule, date);
                    if (employeeCount >= MAX_EMPLOYEES_PER_SHIFT) break;

                    // Tạo ca làm việc
                    EmployeeSchedule employeeSchedule = EmployeeSchedule.builder()
                            .user(employee)
                            .schedule(schedule)
                            .workDate(date)
                            .build();
                    employeeScheduleRepository.save(employeeSchedule);

                    employeeShiftCount.put(employee, shiftsToday + 1);
                    assigned++;

                    if (assigned >= MAX_EMPLOYEES_PER_SHIFT) break;
                }
            }
        }
        System.out.println("Đã tạo ca làm việc cho nhân viên trong tuần này.");
    }


    private void createBookings() {
        // Lấy tất cả user có role là MEMBER
        List<User> members = userRepository.findByRoles_Name(PredefinedRole.MEMBER_ROLE)
                .stream()
                .filter(user -> user.getUserId() >= 15 && user.getUserId() <= 21)
                .collect(Collectors.toList());

        // Lấy dữ liệu cần thiết khác
        List<ShowtimeDetail> showtimeDetails = showtimeDetailRepository.findAll();
        List<FoodItem> foodItems = foodItemRepository.findAll();
        List<FoodCombo> foodCombos = foodComboRepository.findAll();
        List<Promotion> promotions = promotionRepository.findAll();
        List<Coupon> coupons = couponRepository.findAll();

        // Tạo bookings
        createSampleBookings(members, showtimeDetails, foodItems, foodCombos, promotions, coupons);
    }
    private void createSampleBookings(
            List<User> members,
            List<ShowtimeDetail> showtimeDetails,
            List<FoodItem> foodItems,
            List<FoodCombo> foodCombos,
            List<Promotion> promotions,
            List<Coupon> coupons) {

        // 1. Validate all required inputs
        if (members == null || members.isEmpty()) {
            System.out.println("Cannot create bookings - no members available");
            return;
        }
        if (showtimeDetails == null || showtimeDetails.isEmpty()) {
            System.out.println("Cannot create bookings - no showtimes available");
            return;
        }

        // Initialize optional lists if null
        foodItems = foodItems != null ? foodItems : Collections.emptyList();
        foodCombos = foodCombos != null ? foodCombos : Collections.emptyList();
        promotions = promotions != null ? promotions : Collections.emptyList();
        coupons = coupons != null ? coupons : Collections.emptyList();

        Random random = new Random();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime baseDate = now.minusDays(30);

        // 2. Calculate booking distribution safely
        final int targetBookings = 200;
        int bookingsPerMember = targetBookings / members.size();
        int remainingBookings = targetBookings % members.size();

        int bookingCount = 0;
        int memberIndex = 0;

        // 3. Create bookings with safe member access
        while (bookingCount < targetBookings && memberIndex < members.size()) {
            // Safe member access - we've already validated members is not empty
            User user = members.get(memberIndex);

            // Calculate bookings for this member
            int bookingsForMember = bookingsPerMember;
            if (memberIndex < remainingBookings) {
                bookingsForMember++;
            }

            // Create the bookings
            for (int i = 0; i < bookingsForMember && bookingCount < targetBookings; i++) {
                // Select random showtime
                ShowtimeDetail showtimeDetail = showtimeDetails.get(random.nextInt(showtimeDetails.size()));

                // Create and configure booking
                Booking booking = new Booking();
                booking.setBookingId(UUID.randomUUID().toString());
                booking.setUser(user);
                booking.setCustomerId(user.getUserId());

                // Set status and channel (your existing logic)
                if (bookingCount < 20) {
                    booking.setStatus(BookingStatus.CANCELLED);
                    booking.setChannel(random.nextBoolean() ? BookingChannel.ONLINE : BookingChannel.OFFLINE);
                } else if (bookingCount < 40) {
                    booking.setStatus(BookingStatus.EXPIRED);
                    booking.setChannel(BookingChannel.ONLINE);
                } else {
                    booking.setStatus(BookingStatus.PAID);
                    booking.setChannel(bookingCount < 140 ? BookingChannel.ONLINE : BookingChannel.OFFLINE);
                }

                // Set random booking date
                booking.setBookingDate(baseDate.plusDays(random.nextInt(30))
                        .plusHours(random.nextInt(24))
                        .plusMinutes(random.nextInt(60)));

                // Set expiry times (your existing logic)
                if (booking.getChannel() == BookingChannel.ONLINE) {
                    booking.setConfirmExpiryTime(booking.getBookingDate().plusMinutes(15));
                    if (booking.getStatus() == BookingStatus.PAID || random.nextBoolean()) {
                        booking.setPaymentExpiryTime(booking.getBookingDate().plusMinutes(45));
                    }
                }

                // Create tickets
                List<Ticket> tickets = createTicketsForBooking(booking, showtimeDetail);
                booking.setTickets(tickets);

                // Handle cancelled/expired bookings
                if (booking.getStatus() == BookingStatus.CANCELLED ||
                        booking.getStatus() == BookingStatus.EXPIRED) {
                    releaseSeats(tickets, showtimeDetail);
                }

                // Add food items (50% chance)
                if (random.nextBoolean()) {
                    addFoodItemsToBooking(booking, foodItems, foodCombos);
                }

                // Calculate and save booking
                booking.setTotalPrice(calculateTotalPrice(booking));
                bookingRepository.save(booking);
                bookingCount++;
            }

            memberIndex++;
        }
    }

    // Helper method to release seats
    private void releaseSeats(List<Ticket> tickets, ShowtimeDetail showtimeDetail) {
        for (Ticket ticket : tickets) {
            ShowTimeDetailSeat seatDetail = showTimeDetailSeatRepository
                    .findByShowtimeDetailAndSeat(showtimeDetail, ticket.getSeat());
            if (seatDetail != null) {
                seatDetail.setSeatStatus(SeatStatus.AVAILABLE);
                showTimeDetailSeatRepository.save(seatDetail);
            }
        }
    }


    private List<Ticket> createTicketsForBooking(Booking booking, ShowtimeDetail showtimeDetail) {
        List<ShowTimeDetailSeat> availableSeats = showTimeDetailSeatRepository
                .findByShowtimeDetailAndSeatStatus(showtimeDetail, SeatStatus.AVAILABLE);

        Random random = new Random();
        int ticketCount = Math.min(random.nextInt(3) + 1, availableSeats.size()); // 1-3 vé

        List<Ticket> tickets = new ArrayList<>();
        for (int i = 0; i < ticketCount; i++) {
            ShowTimeDetailSeat seatDetail = availableSeats.get(i);

            // Cập nhật trạng thái ghế
            seatDetail.setSeatStatus(SeatStatus.BOOKED);
            showTimeDetailSeatRepository.save(seatDetail);

            // Tạo vé
            Ticket ticket = new Ticket();
            ticket.setBooking(booking);
            ticket.setSeat(seatDetail.getSeat());
            ticket.setShowtimeDetail(showtimeDetail);
            ticket.setPrice(seatDetail.getPrice());

            tickets.add(ticket);
        }
        return tickets;
    }

    private void addFoodItemsToBooking(
            Booking booking,
            List<FoodItem> foodItems,
            List<FoodCombo> foodCombos
    ) {
        Random random = new Random();

        // Thêm món đơn
        if (!foodItems.isEmpty() && random.nextBoolean()) {
            int itemCount = random.nextInt(2) + 1; // 1-2 món
            for (int i = 0; i < itemCount; i++) {
                FoodItem item = foodItems.get(random.nextInt(foodItems.size()));

                BookingFoodItem bfi = new BookingFoodItem();
                bfi.setBooking(booking);
                bfi.setFoodItem(item);
                bfi.setQuantity(random.nextInt(2) + 1); // 1-2 phần

                if (booking.getFoodItems() == null) {
                    booking.setFoodItems(new ArrayList<>());
                }
                booking.getFoodItems().add(bfi);
            }
        }

        // Thêm combo (30% cơ hội)
        if (!foodCombos.isEmpty() && random.nextDouble() < 0.3) {
            FoodCombo combo = foodCombos.get(random.nextInt(foodCombos.size()));

            BookingFoodCombo bfc = new BookingFoodCombo();
            bfc.setBooking(booking);
            bfc.setCombo(combo);
            bfc.setQuantity(1);

            if (booking.getFoodCombos() == null) {
                booking.setFoodCombos(new ArrayList<>());
            }
            booking.getFoodCombos().add(bfc);
        }
    }

    private BigDecimal calculateTotalPrice(Booking booking) {
        BigDecimal total = BigDecimal.ZERO;

        // Calculate ticket prices
        for (Ticket ticket : booking.getTickets()) {
            total = total.add(ticket.getPrice());
        }

        // Calculate food items prices
        if (booking.getFoodItems() != null) {
            for (BookingFoodItem item : booking.getFoodItems()) {
                total = total.add(
                        item.getFoodItem().getPrice()
                                .multiply(BigDecimal.valueOf(item.getQuantity()))
                );
            }
        }

        // Calculate combo prices
        if (booking.getFoodCombos() != null) {
            for (BookingFoodCombo combo : booking.getFoodCombos()) {
                total = total.add(
                        combo.getCombo().getPrice()
                                .multiply(BigDecimal.valueOf(combo.getQuantity()))
                );
            }
        }

        // Apply coupon discount (with zero check)
        if (booking.getCoupon() != null &&
                booking.getCoupon().getDiscountValue().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal discountPercentage = booking.getCoupon().getDiscountValue()
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal discount = total.multiply(discountPercentage);
            total = total.subtract(discount);
        }

        // Apply promotion discount (with zero check)
        if (booking.getPromotion() != null &&
                booking.getPromotion().getDiscountValue().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal discountPercentage = booking.getPromotion().getDiscountValue()
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal discount = total.multiply(discountPercentage);
            total = total.subtract(discount);
        }

        return total.max(BigDecimal.ZERO); // Ensure the price is never negative
    }

    private void createLoyaltyProgram() {
        if (loyaltyRepository.count() == 0) {
            Loyalty loyalty = Loyalty.builder()
                    .programName("Standard Loyalty Program")
                    .description("Standard loyalty program for members")
                    .pointsPerVND(1000)
                    .status(LoyaltyProgramStatus.ACTIVE)
                    .startDate(LocalDate.now())
                    .endDate(LocalDate.now().plusYears(1))
                    .build();

            loyaltyRepository.save(loyalty);

            List<LoyaltyTier> tiers = new ArrayList<>();
            //            tiers.add(new LoyaltyTier("Bronze", 100, 3.0, loyalty));
            //            tiers.add(new LoyaltyTier("Silver", 300, 5.0, loyalty));
            //            tiers.add(new LoyaltyTier("Gold", 500, 10.0, loyalty));
            //            tiers.add(new LoyaltyTier("Platinum", 800, 25.0, loyalty));
            tiers.add(new LoyaltyTier("Bronze", 100, 3.0, loyalty, 1));
            tiers.add(new LoyaltyTier("Silver", 300, 5.0, loyalty, 2));
            tiers.add(new LoyaltyTier("Gold", 500, 10.0, loyalty, 3));
            tiers.add(new LoyaltyTier("Platinum", 800, 25.0, loyalty, 4));

            loyaltyTierRepository.saveAll(tiers);
        }
    }

    private void createUsers() {
        Role adminRole = roleRepository
                .findByName(PredefinedRole.ADMIN_ROLE)
                .orElseThrow(() -> new RuntimeException("Admin role not found"));

        Role employeeRole = roleRepository
                .findByName(PredefinedRole.EMPLOYEE_ROLE)
                .orElseThrow(() -> new RuntimeException("Employee role not found"));
        Role memberRole = roleRepository
                .findByName(PredefinedRole.MEMBER_ROLE)
                .orElseThrow(() -> new RuntimeException("Member role not found"));

        // Create admin user
        User admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .fullName("Admin User")
                .email("admin@cinema.com")
                .identityCard("123456789")
                .phone("0901234567")
                .address("123 Admin Street")
                .gender(Gender.MALE)
                .dateOfBirth(LocalDate.of(1980, 1, 1))
                .status(UserStatus.ACTIVE)
                .isVerify(true)
                .build();
        admin.setRoles(Set.of(adminRole));
        userRepository.save(admin);


        // Create employees
        List<User> employees = new ArrayList<>();
        String[] employeeNames = {"Đức Anh", "Kỳ Anh", "Minh Thiện", "Gia Khiêm", "Hoàng Phúc", "Ngọc Long", "Anh Cương", "Bích Thảo", "Anh Tú", "Quốc Thạnh", "Văn Lượng", "Ngô Tây"
        };

        for (int i = 0; i < employeeNames.length; i++) {
            User employee = User.builder()
                    .username("employee" + (i + 1))
                    .password(passwordEncoder.encode("employee123"))
                    .fullName(employeeNames[i])
                    .email("employee" + (i + 1) + "@cinema.com")
                    .identityCard("EMP00" + (i + 1))
                    .phone("092345678" + i)
                    .address((i + 1) + " Employee Street")
                    .dateOfBirth(LocalDate.of(1990 + i, 1, 1))
                    .status(UserStatus.ACTIVE)
                    .gender(Gender.MALE)
                    .isVerify(true)
                    .build();
            employee.setRoles(Set.of(employeeRole));
            employees.add(employee);
        }
        userRepository.saveAll(employees);

        // Create regular members
        List<User> members = new ArrayList<>();
        String[] firstNames = {"John", "Jane", "Michael", "Emily", "David", "Sarah", "Robert"};
        String[] lastNames = {"Smith", "Johnson", "Williams", "Brown", "Jones", "Miller", "Davis"};

        for (int i = 0; i < firstNames.length; i++) {
            User member = User.builder()
                    .username(firstNames[i].toLowerCase() + i)
                    .password(passwordEncoder.encode("member123"))
                    .fullName(firstNames[i] + " " + lastNames[i])
                    .email(firstNames[i].toLowerCase() + "@example.com")
                    .identityCard("MEM00" + i)
                    .phone("098765432" + i)
                    .address(i + " Member Street")
                    .dateOfBirth(LocalDate.of(1985 + i, (i % 12) + 1, (i % 28) + 1))
                    .status(UserStatus.ACTIVE)
                    .gender(i % 2 == 0 ? Gender.MALE : Gender.FEMALE)
                    .isVerify(true)
                    .roles(Set.of(memberRole))
                    .build();
            members.add(member);
        }
        userRepository.saveAll(members);

        // 4. Gán loyalty tier tương ứng dựa trên thứ tự tạo
        List<LoyaltyTier> allTiers = loyaltyTierRepository.findAll();
        Map<String, LoyaltyTier> tierMap = allTiers.stream()
                .collect(Collectors.toMap(LoyaltyTier::getTierName, Function.identity()));

        // Giả định phân bố cứng: 2 Bronze, 2 Silver, 2 Gold, 1 Platinum
        for (int i = 0; i < members.size(); i++) {
            User member = members.get(i);
            String tierName;
            int points;

            if (i < 2) {
                tierName = "Bronze";
                points = 100;
            } else if (i < 4) {
                tierName = "Silver";
                points = 300;
            } else if (i < 6) {
                tierName = "Gold";
                points = 500;
            } else {
                tierName = "Platinum";
                points = 800;
            }

            LoyaltyTier tier = tierMap.get(tierName);
            CustomerLoyalty customerLoyalty = CustomerLoyalty.builder()
                    .user(member)
                    .loyaltyPoints(points)
                    .currentTier(tier)
                    .currentPoints(points)
                    .build();
            customerLoyaltyRepository.save(customerLoyalty);
        }

        System.out.println("Đã gán loyalty tier và điểm cho các member.");
    }

    private List<CinemaRoom> createCinemaRoomsAndSeats() {
        List<CinemaRoom> cinemaRooms = new ArrayList<>();

        // Standard rooms
        for (int i = 1; i <= 10; i++) {
            CinemaRoom room = CinemaRoom.builder()
                    .roomName("Phòng " + i)
                    .seatHang(String.valueOf(8 + random.nextInt(3))) // 8-10 rows
                    .seatCot(String.valueOf(12 + random.nextInt(4))) // 12-15 columns
                    .screenType(ScreenType.STANDARD)
                    .build();
            cinemaRooms.add(room);
        }

        // IMAX rooms
        for (int i = 11; i <= 15; i++) {
            CinemaRoom room = CinemaRoom.builder()
                    .roomName("Phòng " + i + " IMAX")
                    .seatHang(String.valueOf(10 + random.nextInt(3))) // 10-12 rows
                    .seatCot(String.valueOf(15 + random.nextInt(4))) // 15-18 columns
                    .screenType(ScreenType.IMAX)
                    .build();
            cinemaRooms.add(room);
        }

        // Dolby rooms
        for (int i = 16; i <= 20; i++) {
            CinemaRoom room = CinemaRoom.builder()
                    .roomName("Phòng " + i + " Dolby")
                    .seatHang(String.valueOf(9 + random.nextInt(3))) // 9-11 rows
                    .seatCot(String.valueOf(14 + random.nextInt(3))) // 14-16 columns
                    .screenType(ScreenType.DOLBY)
                    .build();
            cinemaRooms.add(room);
        }

        cinemaRoomRepository.saveAll(cinemaRooms);

        // Create seats for each cinema room
        List<Seat> allSeats = new ArrayList<>();
        for (CinemaRoom room : cinemaRooms) {
            int seatHangInt = Integer.parseInt(room.getSeatHang());
            int seatCotInt = Integer.parseInt(room.getSeatCot());

            for (int i = 0; i < seatHangInt; i++) {
                for (int j = 0; j < seatCotInt; j++) {
                    SeatType seatType = (i >= seatHangInt - 2) ? SeatType.VIP : SeatType.NORMAL;

                    Seat seat = Seat.builder()
                            .cinemaRoom(room)
                            .seatNumber(String.format("%c%d", 'A' + i, j + 1))
                            .type(seatType)
                            .build();
                    allSeats.add(seat);
                }
            }
        }

        seatRepository.saveAll(allSeats);
        return cinemaRooms;
    }

    private List<Genre> createGenres() {
        List<Genre> genres = new ArrayList<>();
        String[] genreNames = {
            "Action",
            "Comedy",
            "Drama",
            "Sci-Fi",
            "Horror",
            "Romance",
            "Thriller",
            "Adventure",
            "Fantasy",
            "Animation",
            "Documentary",
            "Crime",
            "Mystery",
            "Family",
            "Western",
            "Musical",
            "War",
            "History",
            "Biography",
            "Sport"
        };

        for (String genreName : genreNames) {
            genres.add(new Genre(null, genreName, null));
        }
        genreRepository.saveAll(genres);
        return genres;
    }

    private List<Actor> createActors() {
        List<Actor> actors = new ArrayList<>();
        String[] actorNames = {
            "Tom Hanks", "Meryl Streep", "Leonardo DiCaprio", "Scarlett Johansson",
            "Robert Downey Jr.", "Jennifer Lawrence", "Brad Pitt", "Angelina Jolie",
            "Denzel Washington", "Emma Stone", "Johnny Depp", "Natalie Portman",
            "Chris Hemsworth", "Charlize Theron", "Will Smith", "Cate Blanchett",
            "Matt Damon", "Anne Hathaway", "Ryan Gosling", "Emma Watson"
        };

        for (String actorName : actorNames) {
            actors.add(new Actor(null, actorName, null));
        }
        actorRepository.saveAll(actors);
        return actors;
    }

    private List<Movie> createMovies() {
        List<Movie> movies = new ArrayList<>();

        // Movie 1
        Movie movie1 = Movie.builder()
                .title("Avengers: Endgame")
                .releaseDate(LocalDate.of(2019, 4, 26))
                .productionCompany("Marvel Studios")
                .runningTime("181")
                .version(MovieVersion._3D)
                .director("Anthony Russo")
                .trailerUrl("https://youtu.be/TcMBFSGVi1c")
                .description("Avengers assemble for one final battle against Thanos.")
                .ageRating("PG-13")
                .posterUrl(
                        "https://m.media-amazon.com/images/M/MV5BMTc5MDE2ODcwNV5BMl5BanBnXkFtZTgwMzI2NzQ2NzM@._V1_.jpg")
                .rating(8.4)
                .purchasePrice(new BigDecimal("2500000"))
                .purchaseDate(LocalDate.of(2019, 3, 15))
                .build();
        movies.add(movie1);

        // Movie 2
        Movie movie2 = Movie.builder()
                .title("The Shawshank Redemption")
                .releaseDate(LocalDate.of(1994, 9, 23))
                .productionCompany("Castle Rock Entertainment")
                .runningTime("142")
                .version(MovieVersion._2D)
                .director("Frank Darabont")
                .trailerUrl("https://youtu.be/6hB3S9bIaco")
                .description(
                        "Two imprisoned men bond over a number of years, finding solace and eventual redemption through acts of common decency.")
                .ageRating("R")
                .posterUrl(
                        "https://m.media-amazon.com/images/M/MV5BNDE3ODcxYzMtY2YzZC00NmNlLWJiNDMtZDViZWM2MzIxZDYwXkEyXkFqcGdeQXVyNjAwNDUxODI@._V1_.jpg")
                .rating(9.3)
                .purchasePrice(new BigDecimal("2500000"))
                .purchaseDate(LocalDate.of(1994, 8, 10))
                .build();
        movies.add(movie2);

        // Movie 3
        Movie movie3 = Movie.builder()
                .title("Inception")
                .releaseDate(LocalDate.of(2010, 7, 16))
                .productionCompany("Warner Bros.")
                .runningTime("148")
                .version(MovieVersion._3D)
                .director("Christopher Nolan")
                .trailerUrl("https://youtu.be/YoHD9XEInc0")
                .description(
                        "A thief who steals corporate secrets through the use of dream-sharing technology is given the inverse task of planting an idea into the mind of a C.E.O.")
                .ageRating("PG-13")
                .posterUrl(
                        "https://m.media-amazon.com/images/M/MV5BMjAxMzY3NjcxNF5BMl5BanBnXkFtZTcwNTI5OTM0Mw@@._V1_.jpg")
                .rating(8.8)
                .purchasePrice(new BigDecimal("2500000"))
                .purchaseDate(LocalDate.of(2010, 6, 20))
                .build();
        movies.add(movie3);

        // Movie 4
        Movie movie4 = Movie.builder()
                .title("Parasite")
                .releaseDate(LocalDate.of(2019, 5, 30))
                .productionCompany("CJ Entertainment")
                .runningTime("132")
                .version(MovieVersion._2D)
                .director("Bong Joon-ho")
                .trailerUrl("https://youtu.be/5xH0HfJHsaY")
                .description(
                        "Greed and class discrimination threaten the newly formed symbiotic relationship between the wealthy Park family and the destitute Kim clan.")
                .ageRating("R")
                .posterUrl(
                        "https://m.media-amazon.com/images/M/MV5BYWZjMjk3ZTItODQ2ZC00NTY5LWE0ZDYtZTI3MjcwN2Q5NTVkXkEyXkFqcGdeQXVyODk4OTc3MTY@._V1_.jpg")
                .rating(8.5)
                .purchasePrice(new BigDecimal("2500000"))
                .purchaseDate(LocalDate.of(2019, 4, 25))
                .build();
        movies.add(movie4);

        // Movie 5
        Movie movie5 = Movie.builder()
                .title("Toy Story 4")
                .releaseDate(LocalDate.of(2019, 6, 21))
                .productionCompany("Pixar")
                .runningTime("100")
                .version(MovieVersion._3D)
                .director("Josh Cooley")
                .trailerUrl("https://youtu.be/wmiIUN-7qhE")
                .description(
                        "When a new toy called Forky joins Woody and the gang, a road trip alongside old and new friends reveals how big the world can be for a toy.")
                .ageRating("G")
                .posterUrl(
                        "https://m.media-amazon.com/images/M/MV5BMTYzMDM4NzkxOV5BMl5BanBnXkFtZTgwNzM1Mzg2NzM@._V1_.jpg")
                .rating(7.7)
                .purchasePrice(new BigDecimal("2500000"))
                .purchaseDate(LocalDate.of(2019, 5, 15))
                .build();
        movies.add(movie5);

        // Movie 6
        Movie movie6 = Movie.builder()
                .title("The Dark Knight")
                .releaseDate(LocalDate.of(2008, 7, 18))
                .productionCompany("Warner Bros.")
                .runningTime("152")
                .version(MovieVersion._2D)
                .director("Christopher Nolan")
                .trailerUrl("https://youtu.be/EXeTwQWrcwY")
                .description(
                        "When the menace known as the Joker wreaks havoc and chaos on the people of Gotham, Batman must accept one of the greatest psychological and physical tests of his ability to fight injustice.")
                .ageRating("PG-13")
                .posterUrl(
                        "https://m.media-amazon.com/images/M/MV5BMTMxNTMwODM0NF5BMl5BanBnXkFtZTcwODAyMTk2Mw@@._V1_.jpg")
                .rating(9.0)
                .purchasePrice(new BigDecimal("2800000"))
                .purchaseDate(LocalDate.of(2008, 6, 10))
                .build();
        movies.add(movie6);

        // Movie 7
        Movie movie7 = Movie.builder()
                .title("Spirited Away")
                .releaseDate(LocalDate.of(2001, 7, 20))
                .productionCompany("Studio Ghibli")
                .runningTime("125")
                .version(MovieVersion._2D)
                .director("Hayao Miyazaki")
                .trailerUrl("https://youtu.be/ByXuk9QqQkk")
                .description(
                        "During her family's move to the suburbs, a sullen 10-year-old girl wanders into a world ruled by gods, witches, and spirits, and where humans are changed into beasts.")
                .ageRating("PG")
                .posterUrl(
                        "https://m.media-amazon.com/images/M/MV5BMjlmZmI5MDctNDE2YS00YWE0LWE5ZWItZDBhYWQ0NTcxNWRhXkEyXkFqcGdeQXVyMTMxODk2OTU@._V1_.jpg")
                .rating(8.6)
                .purchasePrice(new BigDecimal("1500000"))
                .purchaseDate(LocalDate.of(2001, 6, 15))
                .build();
        movies.add(movie7);

        // Movie 8
        Movie movie8 = Movie.builder()
                .title("Joker")
                .releaseDate(LocalDate.of(2019, 10, 4))
                .productionCompany("Warner Bros.")
                .runningTime("122")
                .version(MovieVersion._2D)
                .director("Todd Phillips")
                .trailerUrl("https://youtu.be/zAGVQLHvwOY")
                .description(
                        "In Gotham City, mentally troubled comedian Arthur Fleck is disregarded and mistreated by society. He then embarks on a downward spiral of revolution and bloody crime. This path brings him face-to-face with his alter-ego: the Joker.")
                .ageRating("R")
                .posterUrl(
                        "https://m.media-amazon.com/images/M/MV5BNGVjNWI4ZGUtNzE0MS00YTJmLWE0ZDctN2ZiYTk2YmI3NTYyXkEyXkFqcGdeQXVyMTkxNjUyNQ@@._V1_.jpg")
                .rating(8.4)
                .purchasePrice(new BigDecimal("2500000"))
                .purchaseDate(LocalDate.of(2019, 9, 1))
                .build();
        movies.add(movie8);

        // Movie 9
        Movie movie9 = Movie.builder()
                .title("Avatar")
                .releaseDate(LocalDate.of(2009, 12, 18))
                .productionCompany("20th Century Fox")
                .runningTime("162")
                .version(MovieVersion._3D)
                .director("James Cameron")
                .trailerUrl("https://youtu.be/5PSNL1qE6VY")
                .description(
                        "A paraplegic Marine dispatched to the moon Pandora on a unique mission becomes torn between following his orders and protecting the world he feels is his home.")
                .ageRating("PG-13")
                .posterUrl("https://m.media-amazon.com/images/I/51IT55UhhLL._UF894,1000_QL80_.jpg")
                .rating(7.9)
                .purchasePrice(new BigDecimal("2500000"))
                .purchaseDate(LocalDate.of(2009, 11, 5))
                .build();
        movies.add(movie9);

        // Movie 10
        Movie movie10 = Movie.builder()
                .title("The Lion King")
                .releaseDate(LocalDate.of(2019, 7, 19))
                .productionCompany("Walt Disney Pictures")
                .runningTime("118")
                .version(MovieVersion._3D)
                .director("Jon Favreau")
                .trailerUrl("https://youtu.be/7TavVZMewpY")
                .description(
                        "After the murder of his father, a young lion prince flees his kingdom only to learn the true meaning of responsibility and bravery.")
                .ageRating("PG")
                .posterUrl(
                        "https://m.media-amazon.com/images/M/MV5BMjIwMjE1Nzc4NV5BMl5BanBnXkFtZTgwNDg4OTA1NzM@._V1_.jpg")
                .rating(6.8)
                .purchasePrice(new BigDecimal("2500000"))
                .purchaseDate(LocalDate.of(2019, 6, 20))
                .build();
        movies.add(movie10);

        // Movie 11
        Movie movie11 = Movie.builder()
                .title("Interstellar")
                .releaseDate(LocalDate.of(2014, 11, 7))
                .productionCompany("Paramount Pictures")
                .runningTime("169")
                .version(MovieVersion._3D)
                .director("Christopher Nolan")
                .trailerUrl("https://youtu.be/zSWdZVtXT7E")
                .description(
                        "A team of explorers travel through a wormhole in space in an attempt to ensure humanity's survival.")
                .ageRating("PG-13")
                .posterUrl(
                        "https://m.media-amazon.com/images/M/MV5BZjdkOTU3MDktN2IxOS00OGEyLWFmMjktY2FiMmZkNWIyODZiXkEyXkFqcGdeQXVyMTMxODk2OTU@._V1_.jpg")
                .rating(8.6)
                .purchasePrice(new BigDecimal("2500000"))
                .purchaseDate(LocalDate.of(2014, 10, 1))
                .build();
        movies.add(movie11);

        // Movie 12
        Movie movie12 = Movie.builder()
                .title("The Godfather")
                .releaseDate(LocalDate.of(1972, 3, 24))
                .productionCompany("Paramount Pictures")
                .runningTime("175")
                .version(MovieVersion._2D)
                .director("Francis Ford Coppola")
                .trailerUrl("https://youtu.be/sY1S34973zA")
                .description(
                        "The aging patriarch of an organized crime dynasty transfers control of his clandestine empire to his reluctant son.")
                .ageRating("R")
                .posterUrl(
                        "https://m.media-amazon.com/images/M/MV5BM2MyNjYxNmUtYTAwNi00MTYxLWJmNWYtYzZlODY3ZTk3OTFlXkEyXkFqcGdeQXVyNzkwMjQ5NzM@._V1_.jpg")
                .rating(9.2)
                .purchasePrice(new BigDecimal("2500000"))
                .purchaseDate(LocalDate.of(1972, 2, 15))
                .build();
        movies.add(movie12);

        // Movie 13
        Movie movie13 = Movie.builder()
                .title("Pulp Fiction")
                .releaseDate(LocalDate.of(1994, 10, 14))
                .productionCompany("Miramax")
                .runningTime("154")
                .version(MovieVersion._2D)
                .director("Quentin Tarantino")
                .trailerUrl("https://youtu.be/s7EdQ4FqbhY")
                .description(
                        "The lives of two mob hitmen, a boxer, a gangster and his wife, and a pair of diner bandits intertwine in four tales of violence and redemption.")
                .ageRating("R")
                .posterUrl(
                        "https://m.media-amazon.com/images/M/MV5BNGNhMDIzZTUtNTBlZi00MTRlLWFjM2ItYzViMjE3YzI5MjljXkEyXkFqcGdeQXVyNzkwMjQ5NzM@._V1_.jpg")
                .rating(8.9)
                .purchasePrice(new BigDecimal("2500000"))
                .purchaseDate(LocalDate.of(1994, 9, 20))
                .build();
        movies.add(movie13);

        // Movie 14
        Movie movie14 = Movie.builder()
                .title("The Matrix")
                .releaseDate(LocalDate.of(1999, 3, 31))
                .productionCompany("Warner Bros.")
                .runningTime("136")
                .version(MovieVersion._3D)
                .director("Lana Wachowski, Lilly Wachowski")
                .trailerUrl("https://youtu.be/vKQi3bBA1y8")
                .description(
                        "A computer hacker learns from mysterious rebels about the true nature of his reality and his role in the war against its controllers.")
                .ageRating("R")
                .posterUrl(
                        "https://m.media-amazon.com/images/M/MV5BNzQzOTk3OTAtNDQ0Zi00ZTVkLWI0MTEtMDllZjNkYzNjNTc4L2ltYWdlXkEyXkFqcGdeQXVyNjU0OTQ0OTY@._V1_.jpg")
                .rating(8.7)
                .purchasePrice(new BigDecimal("2500000"))
                .purchaseDate(LocalDate.of(1999, 2, 25))
                .build();
        movies.add(movie14);

        // Movie 15
        Movie movie15 = Movie.builder()
                .title("Forrest Gump")
                .releaseDate(LocalDate.of(1994, 7, 6))
                .productionCompany("Paramount Pictures")
                .runningTime("142")
                .version(MovieVersion._2D)
                .director("Robert Zemeckis")
                .trailerUrl("https://youtu.be/bLvqoHBptjg")
                .description(
                        "The presidencies of Kennedy and Johnson, the events of Vietnam, Watergate, and other historical events unfold through the perspective of an Alabama man with an IQ of 75.")
                .ageRating("PG-13")
                .posterUrl(
                        "https://m.media-amazon.com/images/M/MV5BNWIwODRlZTUtY2U3ZS00Yzg1LWJhNzYtMmZiYmEyNmU1NjMzXkEyXkFqcGdeQXVyMTQxNzMzNDI@._V1_.jpg")
                .rating(8.8)
                .purchasePrice(new BigDecimal("2500000"))
                .purchaseDate(LocalDate.of(1994, 6, 10))
                .build();
        movies.add(movie15);

        // Movie 16
        Movie movie16 = Movie.builder()
                .title("Titanic")
                .releaseDate(LocalDate.of(1997, 12, 19))
                .productionCompany("Paramount Pictures")
                .runningTime("194")
                .version(MovieVersion._3D)
                .director("James Cameron")
                .trailerUrl("https://youtu.be/kVrqfYjkTdQ")
                .description(
                        "A seventeen-year-old aristocrat falls in love with a kind but poor artist aboard the luxurious, ill-fated R.M.S. Titanic.")
                .ageRating("PG-13")
                .posterUrl(
                        "https://m.media-amazon.com/images/M/MV5BMDdmZGU3NDQtY2E5My00ZTliLWIzOTUtMTY4ZGI1YjdiNjk3XkEyXkFqcGdeQXVyNTA4NzY1MzY@._V1_.jpg")
                .rating(7.9)
                .purchasePrice(new BigDecimal("2500000"))
                .purchaseDate(LocalDate.of(1997, 11, 15))
                .build();
        movies.add(movie16);

        // Movie 17
        Movie movie17 = Movie.builder()
                .title("The Lord of the Rings: The Fellowship of the Ring")
                .releaseDate(LocalDate.of(2001, 12, 19))
                .productionCompany("New Line Cinema")
                .runningTime("178")
                .version(MovieVersion._3D)
                .director("Peter Jackson")
                .trailerUrl("https://youtu.be/V75dMMIW2B4")
                .description(
                        "A meek Hobbit from the Shire and eight companions set out on a journey to destroy the powerful One Ring and save Middle-earth from the Dark Lord Sauron.")
                .ageRating("PG-13")
                .posterUrl(
                        "https://m.media-amazon.com/images/M/MV5BN2EyZjM3NzUtNWUzMi00MTgxLWI0NTctMzY4M2VlOTdjZWRiXkEyXkFqcGdeQXVyNDUzOTQ5MjY@._V1_.jpg")
                .rating(8.8)
                .purchasePrice(new BigDecimal("2500000"))
                .purchaseDate(LocalDate.of(2001, 11, 20))
                .build();
        movies.add(movie17);

        // Movie 18
        Movie movie18 = Movie.builder()
                .title("Jurassic Park")
                .releaseDate(LocalDate.of(1993, 6, 11))
                .productionCompany("Universal Pictures")
                .runningTime("127")
                .version(MovieVersion._3D)
                .director("Steven Spielberg")
                .trailerUrl("https://youtu.be/QWBKEmWWL38")
                .description(
                        "A pragmatic paleontologist visiting an almost complete theme park is tasked with protecting a couple of kids after a power failure causes the park's cloned dinosaurs to run loose.")
                .ageRating("PG-13")
                .posterUrl(
                        "https://m.media-amazon.com/images/M/MV5BMjM2MDgxMDg0Nl5BMl5BanBnXkFtZTgwNTM2OTM5NDE@._V1_.jpg")
                .rating(8.2)
                .purchasePrice(new BigDecimal("2500000"))
                .purchaseDate(LocalDate.of(1993, 5, 5))
                .build();
        movies.add(movie18);

        // Movie 19
        Movie movie19 = Movie.builder()
                .title("Star Wars: Episode IV - A New Hope")
                .releaseDate(LocalDate.of(1977, 5, 25))
                .productionCompany("Lucasfilm")
                .runningTime("121")
                .version(MovieVersion._3D)
                .director("George Lucas")
                .trailerUrl("https://youtu.be/vZ734NWnAHA")
                .description(
                        "Luke Skywalker joins forces with a Jedi Knight, a cocky pilot, a Wookiee and two droids to save the galaxy from the Empire's world-destroying battle station, while also attempting to rescue Princess Leia from the mysterious Darth Vader.")
                .ageRating("PG")
                .posterUrl(
                        "https://m.media-amazon.com/images/M/MV5BNzVlY2MwMjktM2E4OS00Y2Y3LWE3ZjctYzhkZGM3YzA1ZWM2XkEyXkFqcGdeQXVyNzkwMjQ5NzM@._V1_.jpg")
                .rating(8.6)
                .purchasePrice(new BigDecimal("2500000"))
                .purchaseDate(LocalDate.of(2025, 7, 20))
                .build();
        movies.add(movie19);

        // Movie 20
        Movie movie20 = Movie.builder()
                .title("The Silence of the Lambs")
                .releaseDate(LocalDate.of(1991, 2, 14))
                .productionCompany("Orion Pictures")
                .runningTime("118")
                .version(MovieVersion._2D)
                .director("Jonathan Demme")
                .trailerUrl("https://youtu.be/W6Mm8Sbe__o")
                .description(
                        "A young F.B.I. cadet must receive the help of an incarcerated and manipulative cannibal killer to help catch another serial killer, a madman who skins his victims.")
                .ageRating("R")
                .posterUrl(
                        "https://m.media-amazon.com/images/M/MV5BNjNhZTk0ZmEtNjJhMi00YzFlLWE1MmEtYzM1M2ZmMGMwMTU4XkEyXkFqcGdeQXVyNjU0OTQ0OTY@._V1_.jpg")
                .rating(8.6)
                .purchasePrice(new BigDecimal("2500000"))
                .purchaseDate(LocalDate.of(2025, 7, 25))
                .build();
        movies.add(movie20);

        movieRepository.saveAll(movies);
        return movies;
    }

    private void linkMoviesWithGenresAndActors(List<Movie> movies, List<Genre> genres, List<Actor> actors) {
        for (int i = 0; i < movies.size(); i++) {
            Movie movie = movies.get(i);

            // Add genres (2 genres per movie)
            movieGenreRepository.save(new MovieGenre(null, movie, genres.get(i % genres.size())));
            movieGenreRepository.save(new MovieGenre(null, movie, genres.get((i + 1) % genres.size())));

            // Add actors (3 actors per movie)
            movieActorRepository.save(new MovieActor(null, movie, actors.get(i % actors.size())));
            movieActorRepository.save(new MovieActor(null, movie, actors.get((i + 1) % actors.size())));
            movieActorRepository.save(new MovieActor(null, movie, actors.get((i + 2) % actors.size())));
        }
    }

    private void createFoodItemsAndCombos() {
        // Create food items
        FoodItem popcorn = FoodItem.builder()
                .name("Popcorn")
                .price(new BigDecimal("60000"))
                .purchasePrice(new BigDecimal("20000"))
                .quantityAvailable(100)
                .imageUrl("https://westbend.com/cdn/shop/files/vmuhbzldwc2gd6i0f2vz.jpg?v=1727901691")
                .purchaseDate(LocalDate.of(2025, 7, 1))
                .build();

        FoodItem coke = FoodItem.builder()
                .name("Coke")
                .price(new BigDecimal("10000"))
                .purchasePrice(new BigDecimal("3000"))
                .quantityAvailable(150)
                .imageUrl(
                        "https://bizweb.dktcdn.net/100/426/242/products/nuoc-ngot-cocacola-vi-nguyen-ban-320-ml-5545f89b5d434c548a8bff6118a3ed49.jpg?v=1728030027307")
                .purchaseDate(LocalDate.of(2025, 7, 1))
                .build();

        FoodItem hotdog = FoodItem.builder()
                .name("Hotdog")
                .price(new BigDecimal("15000"))
                .purchasePrice(new BigDecimal("5000"))
                .quantityAvailable(80)
                .imageUrl(
                        "https://food.fnr.sndimg.com/content/dam/images/food/plus/fullset/2020/06/08/0/FNM_070120-Grilled-Hot-Dogs_s4x3.jpg.rend.hgtvcom.1280.1280.suffix/1591625198177.webp")
                .purchaseDate(LocalDate.of(2025, 7, 1))
                .build();

        foodItemRepository.saveAll(List.of(popcorn, coke, hotdog));

        // Create combo
        FoodCombo combo1 = FoodCombo.builder()
                .name("Combo 1")
                .price(new BigDecimal("100000"))
                .limitedQuantity(true)
                .quantityAvailable(50)
                .description("Popcorn + Coke")
                .imageUrl(
                        "https://api-website.cinestar.com.vn/media/.thumbswysiwyg/pictures/PICCONNEW/CNS035_COMBO_GAU.png?rand=1723084117")
                .build();

        foodComboRepository.save(combo1);

        // Link food items to combo
        FoodComboItem ci1 = new FoodComboItem(null, combo1, popcorn, 1);
        FoodComboItem ci2 = new FoodComboItem(null, combo1, coke, 1);
        foodComboItemRepository.saveAll(List.of(ci1, ci2));
    }

    private void createPromotions() {
        List<Promotion> promotions = new ArrayList<>();

        String[] titles = {
            "Khuyến mãi năm mới", "Ưu đãi sinh viên", "Gói gia đình", "Ưu đãi ngày thường",
            "Ưu đãi sinh nhật", "Ưu đãi 2025", "Khuyến mãi mùa hè", "Ưu đãi cuối tuần",
            "Khuyến mãi mùa thu", "Ưu đãi ngày lễ", "Khuyến mãi mùa đông", "Ưu đãi Valentine",
            "Khuyến mãi Tết", "Ưu đãi Halloween", "Khuyến mãi Giáng sinh", "Ưu đãi thành viên mới",
            "Khuyến mãi thành viên VIP", "Ưu đãi đặt vé sớm", "Khuyến mãi đặt vé online", "Ưu đãi combo"
        };

        String[] descriptions = {
            "Giảm 20% cho tất cả vé",
            "Giảm 15% cho sinh viên",
            "Giảm 10% cho vé gia đình (4 người trở lên)",
            "Giảm 25% cho các suất chiếu từ thứ 2 đến thứ 5",
            "Giảm 30% cho khách hàng vào ngày sinh nhật",
            "Giảm 10% cho khách hàng trong năm 2025",
            "Giảm 10% cho tất cả vé trong mùa hè",
            "Giảm 5% cho tất cả vé vào cuối tuần",
            "Giảm 12% cho tất cả vé trong mùa thu",
            "Giảm 18% cho tất cả vé vào ngày lễ",
            "Giảm 15% cho tất cả vé trong mùa đông",
            "Giảm 20% cho cặp đôi vào ngày Valentine",
            "Giảm 25% cho tất cả vé trong dịp Tết",
            "Giảm 22% cho tất cả vé vào dịp Halloween",
            "Giảm 30% cho tất cả vé vào dịp Giáng sinh",
            "Giảm 10% cho thành viên mới",
            "Giảm 15% cho thành viên VIP",
            "Giảm 8% cho đặt vé sớm",
            "Giảm 5% cho đặt vé online",
            "Giảm 5% cho combo bắp nước"
        };

        BigDecimal[] discountValues = {
            BigDecimal.valueOf(20), BigDecimal.valueOf(15), BigDecimal.valueOf(10),
            BigDecimal.valueOf(25), BigDecimal.valueOf(30), BigDecimal.valueOf(10),
            BigDecimal.valueOf(10), BigDecimal.valueOf(5), BigDecimal.valueOf(12),
            BigDecimal.valueOf(18), BigDecimal.valueOf(15), BigDecimal.valueOf(20),
            BigDecimal.valueOf(25), BigDecimal.valueOf(22), BigDecimal.valueOf(30),
            BigDecimal.valueOf(10), BigDecimal.valueOf(15), BigDecimal.valueOf(8),
            BigDecimal.valueOf(5), BigDecimal.valueOf(5)
        };

        for (int i = 0; i < titles.length; i++) {
            int month = (i % 12) + 1;
            LocalDateTime startDate = LocalDateTime.of(2025, month, 1, 0, 0);
            LocalDateTime endDate =
                    startDate.plusMonths(1).withDayOfMonth(28).withHour(23).withMinute(59);

            Promotion promo = Promotion.builder()
                    .title(titles[i])
                    .description(descriptions[i])
                    .startDate(startDate)
                    .endDate(endDate)
                    .discountValue(discountValues[i])
                    .discountType(DiscountType.PERCENTAGE) // Removed, or ensure column is removed if unused
                    .imageUrl(
                            "https://t4.ftcdn.net/jpg/02/62/03/53/360_F_262035364_gGi8uJsPl9uljis8C6oxI0w6AM7MKDLq.jpg")
                    .status(true)
                    .build();

            promotions.add(promo);
        }

        promotionRepository.saveAll(promotions);
    }

    private void createShowtimesAndDetails(List<Movie> movies, List<CinemaRoom> cinemaRooms) {
        List<Showtime> showtimes = new ArrayList<>();
        List<ShowtimeDetail> showtimeDetails = new ArrayList<>();

        // Get some movies for specific scenarios
        Movie movie2 = movies.get(1); // Movie 2: Có showtime chưa có booking
        Movie movie3 = movies.get(2); // Movie 3: Showtime đã qua + có booking
        Movie movie4 = movies.get(3); // Movie 4: Showtime chưa qua + có booking

        // Movie 2: Có showtime chưa có booking
        for (int i = 1; i <= 2; i++) {
            Showtime showtime = new Showtime();
            showtime.setCinemaRoom(cinemaRooms.get(i % cinemaRooms.size()));
            showtime.setMovie(movie2);
            showtimeRepository.save(showtime);

            ShowtimeDetail detail = ShowtimeDetail.builder()
                    .showtime(showtime)
                    .basePrice(BigDecimal.valueOf(100000))
                    .startTime(LocalDateTime.now().plusDays(i).withHour(10).withMinute(0))
                    .endTime(LocalDateTime.now().plusDays(i).withHour(12).withMinute(0))
                    .availableSeats(100)
                    .build();
            showtimeDetails.add(detail);
        }

        // Movie 3: Đã có showtimeDetail đã qua + có ticket
        for (int i = 1; i <= 2; i++) {
            Showtime showtime = new Showtime();
            showtime.setCinemaRoom(cinemaRooms.get(i % cinemaRooms.size()));
            showtime.setMovie(movie3);
            showtimeRepository.save(showtime);

            ShowtimeDetail detail = ShowtimeDetail.builder()
                    .showtime(showtime)
                    .basePrice(BigDecimal.valueOf(120000))
                    .startTime(LocalDateTime.now().minusDays(i).withHour(14))
                    .endTime(LocalDateTime.now().minusDays(i).withHour(16))
                    .availableSeats(100)
                    .build();
            showtimeDetails.add(detail);
        }

        // Movie 4: ShowtimeDetail tương lai + có ticket
        for (int i = 1; i <= 2; i++) {
            Showtime showtime = new Showtime();
            showtime.setCinemaRoom(cinemaRooms.get(i % cinemaRooms.size()));
            showtime.setMovie(movie4);
            showtimeRepository.save(showtime);

            ShowtimeDetail detail = ShowtimeDetail.builder()
                    .showtime(showtime)
                    .basePrice(BigDecimal.valueOf(130000))
                    .startTime(LocalDateTime.now().plusDays(i).withHour(18))
                    .endTime(LocalDateTime.now().plusDays(i).withHour(20))
                    .availableSeats(100)
                    .build();
            showtimeDetails.add(detail);
        }

        // Check for duplicate showtimes (same movie at same time in different rooms)
        Map<LocalDateTime, Map<Movie, List<ShowtimeDetail>>> detailsByTimeAndMovie = showtimeDetails.stream()
                .collect(Collectors.groupingBy(
                        ShowtimeDetail::getStartTime,
                        Collectors.groupingBy(detail -> detail.getShowtime().getMovie())));

        // Process each time slot
        for (Map.Entry<LocalDateTime, Map<Movie, List<ShowtimeDetail>>> timeEntry : detailsByTimeAndMovie.entrySet()) {
            LocalDateTime time = timeEntry.getKey();

            // Process each movie at this time
            for (Map.Entry<Movie, List<ShowtimeDetail>> movieEntry :
                    timeEntry.getValue().entrySet()) {
                List<ShowtimeDetail> duplicates = movieEntry.getValue();

                // If more than one showtime for same movie at same time in different rooms
                if (duplicates.size() > 1) {
                    System.out.println("Found " + duplicates.size() + " showtimes for movie "
                            + movieEntry.getKey().getTitle() + " at " + time);

                    // Modify the times to be staggered by 30 minutes
                    for (int i = 1; i < duplicates.size(); i++) {
                        ShowtimeDetail detail = duplicates.get(i);
                        LocalDateTime newStartTime = detail.getStartTime().plusMinutes(30 * i);
                        LocalDateTime newEndTime = detail.getEndTime().plusMinutes(30 * i);

                        System.out.println("Changing showtime " + detail.getShowtimeDetailId() + " from "
                                + detail.getStartTime() + " to " + newStartTime);

                        detail.setStartTime(newStartTime);
                        detail.setEndTime(newEndTime);
                    }
                }
            }
        }

        // Save all showtime details
        showtimeDetailRepository.saveAll(showtimeDetails);

        // Create seats for each showtime detail
        List<ShowTimeDetailSeat> showTimeDetailSeats = new ArrayList<>();
        for (ShowtimeDetail detail : showtimeDetails) {
            List<Seat> roomSeats =
                    seatRepository.findByCinemaRoom(detail.getShowtime().getCinemaRoom());

            for (Seat seat : roomSeats) {
                SeatStatus status = random.nextInt(10) < 8 ? SeatStatus.AVAILABLE : SeatStatus.BOOKED;

                // Calculate seat price based on seat type
                BigDecimal seatPrice = detail.getBasePrice();
                if (seat.getType() == SeatType.VIP) {
                    seatPrice = seatPrice.add(new BigDecimal("20000")); // VIP surcharge
                }

                ShowTimeDetailSeat showTimeDetailSeat = ShowTimeDetailSeat.builder()
                        .showtimeDetail(detail)
                        .seat(seat)
                        .seatStatus(status)
                        .price(seatPrice)
                        .build();

                showTimeDetailSeats.add(showTimeDetailSeat);
            }
        }

        showTimeDetailSeatRepository.saveAll(showTimeDetailSeats);
    }

    private void createCoupons() {
        List<Coupon> coupons = new ArrayList<>();

        Object[][] couponData = {
            {"Chào mừng khách hàng mới", "WELCOME10", 10},
            {"Ưu đãi cho sinh viên", "STUDENT15", 15},
            {"Người dùng may mắn", "LUCKY20", 20},
            {"Khuyến mãi mùa hè", "SUMMER25", 25},
            {"Ưu đãi sinh nhật", "BIRTHDAY30", 30},
            {"Ưu đãi VIP", "VIPONLY", 15},
            {"Đặt vé online", "ONLINE5", 5},
            {"Khách hàng thân thiết", "LOYAL20", 20},
            {"Ưu đãi ngày lễ", "HOLIDAY18", 18},
            {"Đặt vé sớm", "EARLYBIRD8", 8}
        };

        int year = 2025;

        for (int i = 0; i < couponData.length; i++) {
            String name = (String) couponData[i][0];
            String code = (String) couponData[i][1];
            int discount = (int) couponData[i][2];

            boolean status = i % 4 != 0;
            LocalDateTime expiration = LocalDateTime.of(year, (i % 12) + 1, 28, 23, 59);

            Coupon coupon = Coupon.builder()
                    .name(name)
                    .code(code.toUpperCase())
                    .discountValue(BigDecimal.valueOf(discount))
                    .expirationDate(expiration)
                    .usageLimit(100)
                    .usageCount(0)
                    .status(status)
                    .build();

            coupons.add(coupon);
        }

        couponRepository.saveAll(coupons);
    }
}


