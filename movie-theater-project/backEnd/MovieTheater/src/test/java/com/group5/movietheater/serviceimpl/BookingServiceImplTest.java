package com.group5.movietheater.serviceimpl;

import com.group5.movietheater.repository.*;
import com.group5.movietheater.mapper.BookingMapper;
import com.group5.movietheater.service.EmailService;
import com.group5.movietheater.service.QRCodeService;
import com.group5.movietheater.service.PrintService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.entity.*;
import com.group5.movietheater.enums.BookingStatus;
import com.group5.movietheater.enums.BookingChannel;
import com.group5.movietheater.enums.SeatStatus;
import com.group5.movietheater.exception.exceptions.BadRequestException;
import com.group5.movietheater.exception.exceptions.NotFoundException;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.lang.reflect.InvocationTargetException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import com.group5.movietheater.dto.request.BookingRequest;
import com.group5.movietheater.entity.ShowtimeDetail;
import com.group5.movietheater.entity.Seat;
import com.group5.movietheater.entity.ShowTimeDetailSeat;
import com.group5.movietheater.enums.SeatType;
import com.group5.movietheater.entity.CinemaRoom;
import com.group5.movietheater.enums.SeatStatus;
import com.group5.movietheater.entity.Ticket;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.group5.movietheater.exception.exceptions.ConflictException;
import com.group5.movietheater.exception.exceptions.ResourceNotFoundException;
import com.group5.movietheater.dto.request.FoodOnlyBookingRequest;
import com.group5.movietheater.entity.FoodItem;
import com.group5.movietheater.entity.FoodCombo;
import com.group5.movietheater.entity.BookingFoodItem;
import com.group5.movietheater.entity.BookingFoodCombo;
import com.group5.movietheater.dto.request.FoodItemOrder;
import com.group5.movietheater.dto.request.FoodComboOrder;
import com.group5.movietheater.entity.CustomerLoyalty;
import com.group5.movietheater.entity.LoyaltyTier;
import com.group5.movietheater.entity.PointHistory;
import com.group5.movietheater.enums.PointHistoryType;
import com.group5.movietheater.dto.response.BookingPreviewResponse;

@ExtendWith(MockitoExtension.class)
public class BookingServiceImplTest {
    @Mock private UserRepository userRepository;
    @Mock private ShowtimeDetailRepository showtimeDetailRepository;
    @Mock private PromotionRepository promotionRepository;
    @Mock private BookingRepository bookingRepository;
    @Mock private TicketRepository ticketRepository;
    @Mock private ShowTimeDetailSeatRepository showTimeDetailSeatRepository;
    @Mock private TransactionRepository transactionRepository;
    @Mock private FoodItemRepository foodItemRepository;
    @Mock private FoodComboRepository foodComboRepository;
    @Mock private CouponRepository couponRepository;
    @Mock private CustomerLoyaltyRepository customerLoyaltyRepository;
    @Mock private PointHistoryRepository pointHistoryRepository;
    @Mock private BookingMapper bookingMapper;
    @Mock private QRCodeService qrCodeService;
    @Mock private EmailService emailService;
    @Mock private PrintService printService;

    @InjectMocks
    private BookingServiceImpl bookingService;

    @BeforeEach
    void setUp() {
        // MockitoExtension handles openMocks automatically
    }

    @Test
    void processQRScan_BookingNotFound() {
        when(bookingRepository.findById(anyString())).thenReturn(Optional.empty());
        User user = new User();
        assertThrows(NotFoundException.class, () -> bookingService.processQRScan("id", user));
    }

    @Test
    void processQRScan_Member_InvalidStatus() {
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.PENDING);
        when(bookingRepository.findById(anyString())).thenReturn(Optional.of(booking));
        User user = new User();
        Role memberRole = new Role();
        memberRole.setName("MEMBER");
        user.setRoles(Set.of(memberRole));
        assertThrows(BadRequestException.class, () -> bookingService.processQRScan("id", user));
    }

    @Test
    void processQRScan_Member_ValidStatus() {
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.PAID);
        when(bookingRepository.findById(anyString())).thenReturn(Optional.of(booking));
        User user = new User();
        Role memberRole = new Role();
        memberRole.setName("MEMBER");
        user.setRoles(Set.of(memberRole));
        ResponseObject resp = bookingService.processQRScan("id", user);
        assertEquals(200, resp.getStatusCode());
        assertEquals("Booking details retrieved successfully", resp.getMessage());
    }

    @Test
    void processQRScan_Employee_NotPaid() {
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.PENDING);
        when(bookingRepository.findById(anyString())).thenReturn(Optional.of(booking));
        User user = new User();
        Role empRole = new Role();
        empRole.setName("EMPLOYEE");
        user.setRoles(Set.of(empRole));
        assertThrows(BadRequestException.class, () -> bookingService.processQRScan("id", user));
    }

    @Test
    void processQRScan_Employee_Paid() {
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.PAID);
        when(bookingRepository.findById(anyString())).thenReturn(Optional.of(booking));
        User user = new User();
        Role empRole = new Role();
        empRole.setName("EMPLOYEE");
        user.setRoles(Set.of(empRole));
        when(printService.getAvailablePrinters()).thenReturn(List.of("Printer1"));
        doNothing().when(printService).printMultipleTickets(anyString(), anyList());
        ResponseObject resp = bookingService.processQRScan("id", user);
        assertEquals(200, resp.getStatusCode());
        assertEquals("Booking processed successfully", resp.getMessage());
    }

    @Test
    void processQRScan_UnauthorizedRole() {
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.PAID);
        when(bookingRepository.findById(anyString())).thenReturn(Optional.of(booking));
        User user = new User();
        Role role = new Role();
        role.setName("GUEST");
        user.setRoles(Set.of(role));
        assertThrows(BadRequestException.class, () -> bookingService.processQRScan("id", user));
    }

    @Test
    void createBooking_Conflict_UnfinishedBooking() {
        when(bookingRepository.findAllByUserEmailAndStatusIn(anyString(), anyList())).thenReturn(List.of(new Booking()));
        BookingRequest req = new BookingRequest();
        assertThrows(ConflictException.class, () -> bookingService.createBooking("email", req));
    }

    @Test
    void createBooking_UserNotFound() {
        when(bookingRepository.findAllByUserEmailAndStatusIn(anyString(), anyList())).thenReturn(List.of());
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        BookingRequest req = new BookingRequest();
        assertThrows(ResourceNotFoundException.class, () -> bookingService.createBooking("email", req));
    }

    @Test
    void createBooking_ShowtimeNotFound() {
        when(bookingRepository.findAllByUserEmailAndStatusIn(anyString(), anyList())).thenReturn(List.of());
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(new User()));
        BookingRequest req = new BookingRequest();
        req.setShowtimeDetailId(1L);
        when(showtimeDetailRepository.findById(anyLong())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> bookingService.createBooking("email", req));
    }

    @Test
    void createBooking_ValidateShowtime_Deleted() {
        when(bookingRepository.findAllByUserEmailAndStatusIn(anyString(), anyList())).thenReturn(List.of());
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(new User()));
        ShowtimeDetail showtimeDetail = new ShowtimeDetail();
        showtimeDetail.setShowtime(new com.group5.movietheater.entity.Showtime());
        showtimeDetail.getShowtime().setDeleted(true);
        when(showtimeDetailRepository.findById(anyLong())).thenReturn(Optional.of(showtimeDetail));
        BookingRequest req = new BookingRequest();
        req.setShowtimeDetailId(1L);
        assertThrows(ConflictException.class, () -> bookingService.createBooking("email", req));
    }

    @Test
    void createBooking_ValidateShowtime_Past() {
        when(bookingRepository.findAllByUserEmailAndStatusIn(anyString(), anyList())).thenReturn(List.of());
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(new User()));
        ShowtimeDetail showtimeDetail = new ShowtimeDetail();
        showtimeDetail.setShowtime(new com.group5.movietheater.entity.Showtime());
        showtimeDetail.getShowtime().setDeleted(false);
        showtimeDetail.setStartTime(LocalDateTime.now().minusMinutes(1));
        when(showtimeDetailRepository.findById(anyLong())).thenReturn(Optional.of(showtimeDetail));
        BookingRequest req = new BookingRequest();
        req.setShowtimeDetailId(1L);
        assertThrows(ConflictException.class, () -> bookingService.createBooking("email", req));
    }

    @Test
    void createBooking_ValidateSeats_NotEnough() {
        when(bookingRepository.findAllByUserEmailAndStatusIn(anyString(), anyList())).thenReturn(List.of());
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(new User()));
        ShowtimeDetail showtimeDetail = new ShowtimeDetail();
        showtimeDetail.setShowtime(new com.group5.movietheater.entity.Showtime());
        showtimeDetail.getShowtime().setDeleted(false);
        showtimeDetail.setStartTime(LocalDateTime.now().plusMinutes(10));
        showtimeDetail.setAvailableSeats(1);
        when(showtimeDetailRepository.findById(anyLong())).thenReturn(Optional.of(showtimeDetail));
        BookingRequest req = new BookingRequest();
        req.setShowtimeDetailId(1L);
        req.setSeatIds(List.of(1L, 2L));
        assertThrows(ConflictException.class, () -> bookingService.createBooking("email", req));
    }

    @Test
    void createBooking_ValidateSeats_SeatNotFound() {
        when(bookingRepository.findAllByUserEmailAndStatusIn(anyString(), anyList())).thenReturn(List.of());
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(new User()));
        ShowtimeDetail showtimeDetail = new ShowtimeDetail();
        showtimeDetail.setShowtime(new com.group5.movietheater.entity.Showtime());
        showtimeDetail.getShowtime().setDeleted(false);
        showtimeDetail.setStartTime(LocalDateTime.now().plusMinutes(10));
        showtimeDetail.setAvailableSeats(2);
        when(showtimeDetailRepository.findById(anyLong())).thenReturn(Optional.of(showtimeDetail));
        BookingRequest req = new BookingRequest();
        req.setShowtimeDetailId(1L);
        req.setSeatIds(List.of(1L));
        when(showTimeDetailSeatRepository.findByShowtimeDetailAndSeatId(any(), anyLong())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> bookingService.createBooking("email", req));
    }

    @Test
    void createBooking_Success() {
        when(bookingRepository.findAllByUserEmailAndStatusIn(anyString(), anyList())).thenReturn(List.of());
        User user = new User();
        user.setEmail("test@example.com");
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        ShowtimeDetail showtimeDetail = new ShowtimeDetail();
        showtimeDetail.setShowtime(new com.group5.movietheater.entity.Showtime());
        showtimeDetail.getShowtime().setDeleted(false);
        showtimeDetail.setStartTime(LocalDateTime.now().plusMinutes(10));
        showtimeDetail.setAvailableSeats(2);
        showtimeDetail.setBasePrice(BigDecimal.valueOf(100000));
        when(showtimeDetailRepository.findById(anyLong())).thenReturn(Optional.of(showtimeDetail));
        BookingRequest req = new BookingRequest();
        req.setShowtimeDetailId(1L);
        req.setSeatIds(List.of(1L));
        ShowTimeDetailSeat detailSeat = new ShowTimeDetailSeat();
        Seat seat = new Seat();
        seat.setType(SeatType.NORMAL);
        CinemaRoom cinemaRoom = new CinemaRoom();
        cinemaRoom.setCinemaRoomId(1L);
        seat.setCinemaRoom(cinemaRoom);
        detailSeat.setSeat(seat);
        detailSeat.setSeatStatus(SeatStatus.AVAILABLE);
        detailSeat.setShowtimeDetail(showtimeDetail);
        showtimeDetail.getShowtime().setCinemaRoom(cinemaRoom);
        when(showTimeDetailSeatRepository.findByShowtimeDetailAndSeatId(any(), anyLong())).thenReturn(Optional.of(detailSeat));
        when(ticketRepository.save(any())).thenReturn(new Ticket());
        when(bookingRepository.save(any())).thenReturn(new Booking());
        when(showtimeDetailRepository.save(any())).thenReturn(showtimeDetail);
        when(showTimeDetailSeatRepository.save(any())).thenReturn(detailSeat);
        ResponseObject resp = bookingService.createBooking("email", req);
        assertEquals(200, resp.getStatusCode());
        assertTrue(resp.getMessage().contains("Booking created successfully"));
    }

    @Test
    void getLatestPaidBooking_UserNotFound() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> bookingService.getLatestPaidBooking("email"));
    }

    @Test
    void getLatestPaidBooking_NoPaidBooking() {
        User user = new User();
        user.setEmail("test@example.com");
        Role memberRole = new Role();
        memberRole.setName("MEMBER");
        user.setRoles(Set.of(memberRole));
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(bookingRepository.findFirstByUserAndStatusOrderByBookingDateDesc(any(), any())).thenReturn(Optional.empty());
        ResponseObject resp = bookingService.getLatestPaidBooking("email");
        assertEquals(404, resp.getStatusCode());
        assertEquals("No paid booking found", resp.getMessage());
    }

    @Test
    void getLatestPaidBooking_Success() {
        User user = new User();
        user.setUserId(1L);
        user.setEmail("test@example.com");
        Role memberRole = new Role();
        memberRole.setName("MEMBER");
        user.setRoles(Set.of(memberRole));
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        Booking booking = new Booking();
        booking.setBookingId("B1");
        booking.setStatus(BookingStatus.PAID);
        booking.setBookingDate(LocalDateTime.now());
        booking.setUser(user);
        booking.setTickets(new ArrayList<>());
        booking.setFoodItems(new ArrayList<>());
        booking.setFoodCombos(new ArrayList<>());
        when(bookingRepository.findFirstByUserAndStatusOrderByBookingDateDesc(any(), any())).thenReturn(Optional.of(booking));
        when(transactionRepository.findByBooking(any())).thenReturn(Optional.empty());
        ResponseObject resp = bookingService.getLatestPaidBooking("email");
        assertEquals(200, resp.getStatusCode());
        assertEquals("Latest paid booking details retrieved successfully", resp.getMessage());
    }

    @Test
    void getLatestPaidBooking_Employee_WithCustomerBooking() {
        // Arrange
        User employee = new User();
        employee.setUserId(2L);
        employee.setEmail("employee@test.com");
        employee.setFullName("Employee Test");
        employee.setPhone("0987654321");
        Role employeeRole = new Role();
        employeeRole.setName("EMPLOYEE");
        employee.setRoles(Set.of(employeeRole));
        
        User customer = new User();
        customer.setUserId(3L);
        customer.setEmail("customer@test.com");
        customer.setFullName("Customer Test");
        customer.setPhone("0123456789");
        Role memberRole = new Role();
        memberRole.setName("MEMBER");
        customer.setRoles(Set.of(memberRole));
        
        when(userRepository.findByEmail("employee@test.com")).thenReturn(Optional.of(employee));
        
        Booking booking = new Booking();
        booking.setBookingId("B123");
        booking.setStatus(BookingStatus.PAID);
        booking.setBookingDate(LocalDateTime.now());
        booking.setUser(customer); // Booking thuộc về customer
        booking.setCreatedBy(employee.getUserId()); // Nhưng được tạo bởi employee
        booking.setConfirmedBy(employee.getUserId()); // Và xác nhận bởi employee
        booking.setChannel(BookingChannel.OFFLINE);
        booking.setCustomerPhone("0123456789");
        booking.setTickets(new ArrayList<>());
        booking.setFoodItems(new ArrayList<>());
        booking.setFoodCombos(new ArrayList<>());
        
        when(bookingRepository.findFirstByStatusAndUserOrCreatedByOrConfirmedBy(
            eq(BookingStatus.PAID), eq(employee), eq(employee.getUserId()), eq(employee.getUserId())))
            .thenReturn(Optional.of(booking));
        when(transactionRepository.findByBooking(any())).thenReturn(Optional.empty());
        
        // Act
        ResponseObject response = bookingService.getLatestPaidBooking("employee@test.com");
        
        // Assert
        assertEquals(200, response.getStatusCode());
        assertEquals("Latest paid booking details retrieved successfully", response.getMessage());
        
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) response.getData();
        assertEquals("B123", data.get("bookingId"));
        assertEquals(BookingChannel.OFFLINE, data.get("bookingChannel"));
        
        // Kiểm tra thông tin khách hàng
        @SuppressWarnings("unchecked")
        Map<String, Object> customerInfo = (Map<String, Object>) data.get("customerInfo");
        assertNotNull(customerInfo);
        assertEquals(customer.getUserId(), customerInfo.get("customerId"));
        assertEquals(customer.getFullName(), customerInfo.get("customerName"));
        assertEquals("0123456789", customerInfo.get("customerPhone"));
    }

    @Test
    void getLatestPaidBooking_Employee_OwnBooking() {
        // Test case khi employee đặt booking cho chính mình
        User employee = new User();
        employee.setUserId(2L);
        employee.setEmail("employee@test.com");
        employee.setFullName("Employee Test");
        employee.setPhone("0987654321");
        Role employeeRole = new Role();
        employeeRole.setName("EMPLOYEE");
        employee.setRoles(Set.of(employeeRole));
        
        when(userRepository.findByEmail("employee@test.com")).thenReturn(Optional.of(employee));
        
        Booking booking = new Booking();
        booking.setBookingId("B124");
        booking.setStatus(BookingStatus.PAID);
        booking.setBookingDate(LocalDateTime.now());
        booking.setUser(employee); // Booking thuộc về chính employee
        booking.setCreatedBy(employee.getUserId());
        booking.setConfirmedBy(employee.getUserId());
        booking.setChannel(BookingChannel.ONLINE);
        booking.setTickets(new ArrayList<>());
        booking.setFoodItems(new ArrayList<>());
        booking.setFoodCombos(new ArrayList<>());
        
        when(bookingRepository.findFirstByStatusAndUserOrCreatedByOrConfirmedBy(
            eq(BookingStatus.PAID), eq(employee), eq(employee.getUserId()), eq(employee.getUserId())))
            .thenReturn(Optional.of(booking));
        when(transactionRepository.findByBooking(any())).thenReturn(Optional.empty());
        
        // Act
        ResponseObject response = bookingService.getLatestPaidBooking("employee@test.com");
        
        // Assert
        assertEquals(200, response.getStatusCode());
        
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) response.getData();
        assertEquals("B124", data.get("bookingId"));
        assertEquals(BookingChannel.ONLINE, data.get("bookingChannel"));
        
        // Không có thông tin customerInfo vì đây là booking của chính employee
        assertNull(data.get("customerInfo"));
    }


    @Test
    void getLatestPaidBooking_NoTicketsNoFoodNoCombo() {
        User user = new User();
        user.setEmail("test@example.com");
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        Booking booking = new Booking();
        booking.setBookingId("B11");
        booking.setStatus(BookingStatus.PAID);
        booking.setBookingDate(LocalDateTime.now());
        booking.setUser(user);
        booking.setTickets(new ArrayList<>());
        booking.setFoodItems(new ArrayList<>());
        booking.setFoodCombos(new ArrayList<>());
        booking.setTotalPrice(BigDecimal.valueOf(0));
        when(bookingRepository.findFirstByUserAndStatusOrderByBookingDateDesc(any(), any())).thenReturn(Optional.of(booking));
        when(transactionRepository.findByBooking(any())).thenReturn(Optional.empty());
        ResponseObject resp = bookingService.getLatestPaidBooking("email");
        assertEquals(200, resp.getStatusCode());
        Map<?,?> data = (Map<?,?>) resp.getData();
        assertEquals("B11", data.get("bookingId"));
        assertNull(data.get("movieInfo"));
        assertNull(data.get("tickets"));
        assertNull(data.get("foodItems"));
        assertNull(data.get("foodCombos"));
    }

    @Test
    void createFoodOnlyBooking_UserNotFound() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        FoodOnlyBookingRequest req = new FoodOnlyBookingRequest();
        assertThrows(ResourceNotFoundException.class, () -> bookingService.createFoodOnlyBooking("email", req, null));
    }

    @Test
    void createFoodOnlyBooking_BookingIdNotFound() {
        User user = new User();
        user.setEmail("test@example.com");
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(bookingRepository.findById(anyString())).thenReturn(Optional.empty());
        FoodOnlyBookingRequest req = new FoodOnlyBookingRequest();
        req.setFoodItems(new ArrayList<>());
        req.setFoodCombos(new ArrayList<>());
        ResponseObject resp = bookingService.createFoodOnlyBooking("email", req, "notfound");
        assertEquals(201, resp.getStatusCode());
        assertTrue(resp.getMessage().contains("Food-only booking created"));
    }

    @Test
    void createFoodOnlyBooking_BookingIdWrongUser() {
        User user = new User();
        user.setEmail("user1");
        Booking booking = new Booking();
        booking.setUser(new User());
        booking.getUser().setEmail("other");
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(bookingRepository.findById(anyString())).thenReturn(Optional.of(booking));
        FoodOnlyBookingRequest req = new FoodOnlyBookingRequest();
        assertThrows(BadRequestException.class, () -> bookingService.createFoodOnlyBooking("user1", req, "bid"));
    }

    @Test
    void handleLoyaltyPoints_UserNotMember() throws Exception {
        User user = new User();
        user.setRoles(Set.of());
        Booking booking = new Booking();
        var method = BookingServiceImpl.class.getDeclaredMethod("handleLoyaltyPoints", User.class, Integer.class, Booking.class);
        method.setAccessible(true);
        assertThrows(BadRequestException.class, () -> {
            try { method.invoke(bookingService, user, 10, booking); } catch (Exception e) { throw e.getCause(); }
        });
    }

    @Test
    void handleLoyaltyPoints_LoyaltyNotFound() throws Exception {
        User user = new User();
        Role memberRole = new Role();
        memberRole.setName("MEMBER");
        user.setRoles(Set.of(memberRole));
        when(customerLoyaltyRepository.findByUser(any())).thenReturn(Optional.empty());
        Booking booking = new Booking();
        var method = BookingServiceImpl.class.getDeclaredMethod("handleLoyaltyPoints", User.class, Integer.class, Booking.class);
        method.setAccessible(true);
        assertThrows(ResourceNotFoundException.class, () -> {
            try { method.invoke(bookingService, user, 10, booking); } catch (Exception e) { throw e.getCause(); }
        });
    }

    @Test
    void handleLoyaltyPoints_ExceedPoints() throws Exception {
        User user = new User();
        Role memberRole = new Role();
        memberRole.setName("MEMBER");
        user.setRoles(Set.of(memberRole));
        CustomerLoyalty loyalty = new CustomerLoyalty();
        loyalty.setCurrentPoints(5);
        when(customerLoyaltyRepository.findByUser(any())).thenReturn(Optional.of(loyalty));
        Booking booking = new Booking();
        var method = BookingServiceImpl.class.getDeclaredMethod("handleLoyaltyPoints", User.class, Integer.class, Booking.class);
        method.setAccessible(true);
        assertThrows(BadRequestException.class, () -> {
            try { method.invoke(bookingService, user, 10, booking); } catch (Exception e) { throw e.getCause(); }
        });
    }

    @Test
    void handleLoyaltyPoints_NonPositivePoints() throws Exception {
        User user = new User();
        Role memberRole = new Role();
        memberRole.setName("MEMBER");
        user.setRoles(Set.of(memberRole));
        CustomerLoyalty loyalty = new CustomerLoyalty();
        loyalty.setCurrentPoints(10);
        when(customerLoyaltyRepository.findByUser(any())).thenReturn(Optional.of(loyalty));
        Booking booking = new Booking();
        var method = BookingServiceImpl.class.getDeclaredMethod("handleLoyaltyPoints", User.class, Integer.class, Booking.class);
        method.setAccessible(true);
        assertThrows(BadRequestException.class, () -> {
            try { method.invoke(bookingService, user, 0, booking); } catch (Exception e) { throw e.getCause(); }
        });
    }

    @Test
    void handleLoyaltyPoints_Success() throws Exception {
        User user = new User();
        Role memberRole = new Role();
        memberRole.setName("MEMBER");
        user.setRoles(Set.of(memberRole));
        CustomerLoyalty loyalty = new CustomerLoyalty();
        loyalty.setCurrentPoints(100);
        when(customerLoyaltyRepository.findByUser(any())).thenReturn(Optional.of(loyalty));
        when(customerLoyaltyRepository.save(any())).thenReturn(loyalty);
        when(pointHistoryRepository.save(any())).thenReturn(new PointHistory());
        Booking booking = new Booking();
        // Thêm vé để tổng giá > 10,000
        Ticket ticket = new Ticket();
        Seat seat = new Seat();
        seat.setType(SeatType.NORMAL);
        ticket.setSeat(seat);
        ShowtimeDetail showtimeDetail = new ShowtimeDetail();
        showtimeDetail.setBasePrice(BigDecimal.valueOf(20000));
        ticket.setShowtimeDetail(showtimeDetail);
        booking.setTickets(List.of(ticket));
        booking.setFoodItems(new ArrayList<>());
        booking.setFoodCombos(new ArrayList<>());
        booking.setTotalPrice(BigDecimal.valueOf(20000));
        var method = BookingServiceImpl.class.getDeclaredMethod("handleLoyaltyPoints", User.class, Integer.class, Booking.class);
        method.setAccessible(true);
        BigDecimal discount = (BigDecimal) method.invoke(bookingService, user, 10, booking);
        assertEquals(BigDecimal.valueOf(10000), discount);
        assertEquals(90, loyalty.getCurrentPoints());
    }

    @Test
    void confirmBooking_UserNotFound() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> bookingService.confirmBooking("email", null, null, null, null));
    }

    @Test
    void confirmBooking_BookingNotFound() {
        User user = new User();
        user.setEmail("test@example.com");
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(bookingRepository.findFirstByUserAndStatus(any(), any())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> bookingService.confirmBooking("email", null, null, null, null));
    }

    @Test
    void confirmBooking_Expired() {
        User user = new User();
        user.setEmail("test@example.com");
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        Booking booking = new Booking();
        booking.setConfirmExpiryTime(LocalDateTime.now().minusMinutes(1));
        when(bookingRepository.findFirstByUserAndStatus(any(), any())).thenReturn(Optional.of(booking));
        assertThrows(ConflictException.class, () -> bookingService.confirmBooking("email", null, null, null, null));
    }

    @Test
    void confirmBooking_LoyaltyNotFound() {
        User user = new User();
        Role memberRole = new Role();
        memberRole.setName("MEMBER");
        user.setRoles(Set.of(memberRole));
        user.setEmail("test@example.com");
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        Booking booking = new Booking();
        booking.setConfirmExpiryTime(LocalDateTime.now().plusMinutes(10));
        when(bookingRepository.findFirstByUserAndStatus(any(), any())).thenReturn(Optional.of(booking));
        when(customerLoyaltyRepository.findByUser(any())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> bookingService.confirmBooking("email", null, null, null, null));
    }

    @Test
    void confirmBooking_Success() {
        User user = new User();
        user.setUserId(1L);
        user.setFullName("Test User");
        user.setPhone("0123456789");
        user.setEmail("test@example.com");
        Role memberRole = new Role();
        memberRole.setName("MEMBER");
        user.setRoles(Set.of(memberRole));
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        Booking booking = new Booking();
        booking.setBookingId("BID123");
        booking.setConfirmExpiryTime(LocalDateTime.now().plusMinutes(10));
        booking.setStatus(BookingStatus.PENDING);
        booking.setUser(user);
        booking.setTickets(new ArrayList<>());
        booking.setFoodItems(new ArrayList<>());
        booking.setFoodCombos(new ArrayList<>());
        booking.setPaymentExpiryTime(LocalDateTime.now().plusMinutes(10));
        booking.setPointsUsed(10); // > 0 để không null
        when(bookingRepository.findFirstByUserAndStatus(any(), any())).thenReturn(Optional.of(booking));
        CustomerLoyalty loyalty = new CustomerLoyalty();
        loyalty.setCurrentPoints(100);
        LoyaltyTier tier = new LoyaltyTier();
        tier.setDiscountPercentage(10.0);
        tier.setThresholdPoints(50);
        tier.setTierName("Gold");
        loyalty.setCurrentTier(tier);
        when(customerLoyaltyRepository.findByUser(any())).thenReturn(Optional.of(loyalty));
        when(customerLoyaltyRepository.save(any())).thenReturn(loyalty);
        when(pointHistoryRepository.save(any())).thenReturn(new PointHistory());
        when(bookingRepository.save(any())).thenReturn(booking);
        ResponseObject resp = bookingService.confirmBooking("email", null, null, null, 10);
        assertEquals(200, resp.getStatusCode());
        assertTrue(resp.getMessage().contains("Xác nhận booking thành công"));
    }

    @Test
    void getPriceBeforeConfirm_UserNotFound() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> bookingService.GetPriceBeforeConfirm("email", null, null, null, null));
    }

    @Test
    void getPriceBeforeConfirm_BookingNotFound() {
        User user = new User();
        user.setEmail("test@example.com");
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(bookingRepository.findFirstByUserAndStatus(any(), any())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> bookingService.GetPriceBeforeConfirm("email", null, null, null, null));
    }

    @Test
    void getPriceBeforeConfirm_Success() {
        User user = new User();
        user.setUserId(1L);
        user.setFullName("Test User");
        user.setPhone("0123456789");
        user.setEmail("test@example.com");
        Role memberRole = new Role();
        memberRole.setName("MEMBER");
        user.setRoles(Set.of(memberRole));
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        Booking booking = new Booking();
        booking.setBookingId("BID123");
        booking.setConfirmExpiryTime(LocalDateTime.now().plusMinutes(10));
        booking.setStatus(BookingStatus.PENDING);
        booking.setUser(user);
        booking.setTickets(new ArrayList<>());
        booking.setFoodItems(new ArrayList<>());
        booking.setFoodCombos(new ArrayList<>());
        booking.setPaymentExpiryTime(LocalDateTime.now().plusMinutes(10));
        booking.setPointsUsed(10);
        when(bookingRepository.findFirstByUserAndStatus(any(), any())).thenReturn(Optional.of(booking));
        CustomerLoyalty loyalty = new CustomerLoyalty();
        loyalty.setCurrentPoints(100);
        LoyaltyTier tier = new LoyaltyTier();
        tier.setDiscountPercentage(10.0);
        tier.setThresholdPoints(50);
        tier.setTierName("Gold");
        loyalty.setCurrentTier(tier);
        when(customerLoyaltyRepository.findByUser(any())).thenReturn(Optional.of(loyalty));
        // Xóa các dòng mock không cần thiết
        ResponseObject resp = bookingService.GetPriceBeforeConfirm("email", null, null, null, 10);
        assertEquals(200, resp.getStatusCode());
        assertTrue(resp.getMessage().contains("Get priceBooking thành công"));
    }

    @Test
    void getPendingBooking_UserNotFound() {
        when(userRepository.findByEmail(any())).thenReturn(Optional.empty());
        User user = new User();
        user.setEmail("test@example.com");
        assertThrows(ResourceNotFoundException.class, () -> bookingService.getPendingBooking(user));
    }

    @Test
    void getPendingBooking_BookingNotFound() {
        User user = new User();
        user.setEmail("test@example.com");
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(bookingRepository.findFirstByUserAndStatus(any(), any())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> bookingService.getPendingBooking(user));
    }

    @Test
    void getPendingBooking_Expired() {
        User user = new User();
        user.setEmail("test@example.com");
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        Booking booking = new Booking();
        booking.setConfirmExpiryTime(LocalDateTime.now().minusMinutes(1));
        when(bookingRepository.findFirstByUserAndStatus(any(), any())).thenReturn(Optional.of(booking));
        assertThrows(ConflictException.class, () -> bookingService.getPendingBooking(user));
    }

    @Test
    void getPendingBooking_Success() {
        User user = new User();
        user.setEmail("test@example.com");
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        Booking booking = new Booking();
        booking.setConfirmExpiryTime(LocalDateTime.now().plusMinutes(10));
        booking.setPromotion(null);
        booking.setTickets(new ArrayList<>());
        booking.setFoodItems(new ArrayList<>());
        booking.setFoodCombos(new ArrayList<>());
        when(bookingRepository.findFirstByUserAndStatus(any(), any())).thenReturn(Optional.of(booking));
        BookingPreviewResponse preview = new BookingPreviewResponse();
        when(bookingMapper.toPreviewResponse(any(), any())).thenReturn(preview);
        ResponseObject resp = bookingService.getPendingBooking(user);
        assertEquals(200, resp.getStatusCode());
        assertTrue(resp.getMessage().contains("Pending booking preview fetched successfully"));
    }

    @Test
    void cancelPendingBooking_UserNotFound() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> bookingService.cancelPendingBooking("email"));
    }

    @Test
    void cancelPendingBooking_BookingNotFound() {
        User user = new User();
        user.setEmail("test@example.com");
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(bookingRepository.findFirstByStatusInAndUserOrCreatedByOrderByBookingDateDesc(anyList(), any(), any())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> bookingService.cancelPendingBooking("email"));
    }

    @Test
    void cancelPendingBooking_Success() {
        User user = new User();
        user.setEmail("test@example.com");
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        Booking booking = new Booking();
        booking.setTickets(new ArrayList<>());
        when(bookingRepository.findFirstByStatusInAndUserOrCreatedByOrderByBookingDateDesc(anyList(), any(), any())).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any())).thenReturn(booking);
        ResponseObject resp = bookingService.cancelPendingBooking("email");
        assertEquals(200, resp.getStatusCode());
        assertTrue(resp.getMessage().contains("Booking canceled successfully"));
    }

    @Test
    void cancelBooking_NoTickets() throws Exception {
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.PENDING);
        booking.setTickets(new ArrayList<>());
        when(bookingRepository.save(any())).thenReturn(booking);
        var method = BookingServiceImpl.class.getDeclaredMethod("cancelBooking", Booking.class);
        method.setAccessible(true);
        method.invoke(bookingService, booking);
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
    }

    @Test
    void cancelBooking_WithTicketsAndNoPoints() throws Exception {
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.PENDING);
        Ticket ticket = new Ticket();
        Seat seat = new Seat();
        seat.setId(1L);
        ticket.setSeat(seat);
        ShowtimeDetail showtimeDetail = new ShowtimeDetail();
        showtimeDetail.setShowtimeDetailId(1L);
        showtimeDetail.setAvailableSeats(10);
        CinemaRoom room = new CinemaRoom();
        room.setCinemaRoomId(1L);
        showtimeDetail.setShowtime(new Showtime());
        showtimeDetail.getShowtime().setCinemaRoom(room);
        ticket.setShowtimeDetail(showtimeDetail);
        booking.setTickets(List.of(ticket));
        when(showTimeDetailSeatRepository.findByShowtimeDetailAndSeatId(any(), anyLong())).thenReturn(Optional.of(new ShowTimeDetailSeat()));
        when(showtimeDetailRepository.save(any())).thenReturn(showtimeDetail);
        when(bookingRepository.save(any())).thenReturn(booking);
        var method = BookingServiceImpl.class.getDeclaredMethod("cancelBooking", Booking.class);
        method.setAccessible(true);
        method.invoke(bookingService, booking);
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
    }

    @Test
    void cancelBooking_WithPoints() throws Exception {
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.PENDING);
        booking.setPointsUsed(10);
        User user = new User();
        user.setEmail("test@example.com");
        booking.setUser(user);
        when(customerLoyaltyRepository.findByUser(any())).thenReturn(Optional.of(new CustomerLoyalty()));
        when(customerLoyaltyRepository.save(any())).thenReturn(new CustomerLoyalty());
        when(pointHistoryRepository.save(any())).thenReturn(new PointHistory());
        when(bookingRepository.save(any())).thenReturn(booking);
        var method = BookingServiceImpl.class.getDeclaredMethod("cancelBooking", Booking.class);
        method.setAccessible(true);
        method.invoke(bookingService, booking);
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
    }

    @Test
    void cancelExpiredBooking_NoTickets() throws Exception {
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.PENDING);
        booking.setTickets(new ArrayList<>());
        when(bookingRepository.save(any())).thenReturn(booking);
        var method = BookingServiceImpl.class.getDeclaredMethod("cancelExpiredBooking", Booking.class);
        method.setAccessible(true);
        method.invoke(bookingService, booking);
        assertEquals(BookingStatus.EXPIRED, booking.getStatus());
    }

    @Test
    void cancelExpiredBooking_WithTicketsAndNoPoints() throws Exception {
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.PENDING);
        Ticket ticket = new Ticket();
        Seat seat = new Seat();
        seat.setId(1L);
        ticket.setSeat(seat);
        ShowtimeDetail showtimeDetail = new ShowtimeDetail();
        showtimeDetail.setShowtimeDetailId(1L);
        showtimeDetail.setAvailableSeats(10);
        CinemaRoom room = new CinemaRoom();
        room.setCinemaRoomId(1L);
        showtimeDetail.setShowtime(new Showtime());
        showtimeDetail.getShowtime().setCinemaRoom(room);
        ticket.setShowtimeDetail(showtimeDetail);
        booking.setTickets(List.of(ticket));
        when(showTimeDetailSeatRepository.findByShowtimeDetailAndSeatId(any(), anyLong())).thenReturn(Optional.of(new ShowTimeDetailSeat()));
        when(showtimeDetailRepository.save(any())).thenReturn(showtimeDetail);
        when(bookingRepository.save(any())).thenReturn(booking);
        var method = BookingServiceImpl.class.getDeclaredMethod("cancelExpiredBooking", Booking.class);
        method.setAccessible(true);
        method.invoke(bookingService, booking);
        assertEquals(BookingStatus.EXPIRED, booking.getStatus());
    }

    @Test
    void cancelExpiredBooking_WithPoints() throws Exception {
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.PENDING);
        booking.setPointsUsed(10);
        User user = new User();
        user.setEmail("test@example.com");
        booking.setUser(user);
        when(customerLoyaltyRepository.findByUser(any())).thenReturn(Optional.of(new CustomerLoyalty()));
        when(customerLoyaltyRepository.save(any())).thenReturn(new CustomerLoyalty());
        when(pointHistoryRepository.save(any())).thenReturn(new PointHistory());
        when(bookingRepository.save(any())).thenReturn(booking);
        var method = BookingServiceImpl.class.getDeclaredMethod("cancelExpiredBooking", Booking.class);
        method.setAccessible(true);
        method.invoke(bookingService, booking);
        assertEquals(BookingStatus.EXPIRED, booking.getStatus());
    }

    @Test
    void buildQREmailContent_WithTickets() {
        try {
            Booking booking = new Booking();
            User user = new User();
            user.setFullName("Test User");
            user.setEmail("test@example.com");
            booking.setUser(user);
            booking.setBookingId("BID123");
            booking.setStatus(BookingStatus.PAID);
            Ticket ticket = new Ticket();
            Seat seat = new Seat();
            seat.setSeatNumber("A1");
            ticket.setSeat(seat);
            ShowtimeDetail showtimeDetail = new ShowtimeDetail();
            showtimeDetail.setStartTime(LocalDateTime.now());
            Showtime showtime = new Showtime();
            Movie movie = new Movie();
            movie.setTitle("Test Movie");
            showtime.setMovie(movie);
            CinemaRoom room = new CinemaRoom();
            room.setRoomName("Room 1");
            showtime.setCinemaRoom(room);
            showtimeDetail.setShowtime(showtime);
            ticket.setShowtimeDetail(showtimeDetail);
            booking.setTickets(List.of(ticket));
            booking.setTotalPrice(BigDecimal.valueOf(100000));
            var method = BookingServiceImpl.class.getDeclaredMethod("buildQREmailContent", Booking.class);
            method.setAccessible(true);
            String content = (String) method.invoke(bookingService, booking);
            assertTrue(content.contains("Test User"));
            assertTrue(content.contains("Test Movie"));
            assertTrue(content.contains("A1"));
            assertTrue(content.contains("Room 1"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void buildQREmailContent_NoTickets() {
        try {
            Booking booking = new Booking();
            User user = new User();
            user.setFullName("Test User");
            user.setEmail("test@example.com");
            booking.setUser(user);
            booking.setBookingId("BID123");
            booking.setStatus(BookingStatus.PAID);
            booking.setTickets(new ArrayList<>());
            booking.setTotalPrice(BigDecimal.valueOf(100000));
            var method = BookingServiceImpl.class.getDeclaredMethod("buildQREmailContent", Booking.class);
            method.setAccessible(true);
            String content = (String) method.invoke(bookingService, booking);
            assertTrue(content.contains("Test User"));
            assertTrue(content.contains("BID123"));
            assertTrue(content.contains("100000"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void generateAndEmailQRCode_BookingNotFound() {
        when(bookingRepository.findById(anyString())).thenReturn(Optional.empty());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> bookingService.generateAndEmailQRCode("notfound"));
        assertTrue(ex.getCause() instanceof NotFoundException);
    }

    @Test
    void generateAndEmailQRCode_StatusNotPaid() {
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.PENDING);
        when(bookingRepository.findById(anyString())).thenReturn(Optional.of(booking));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> bookingService.generateAndEmailQRCode("bid"));
        assertTrue(ex.getCause() instanceof BadRequestException);
    }

    @Test
    void generateAndEmailQRCode_Success() {
        try {
            Booking booking = new Booking();
            booking.setStatus(BookingStatus.PAID);
            User user = new User();
            user.setFullName("Test User");
            user.setEmail("test@example.com");
            booking.setUser(user);
            booking.setBookingId("BID123");
            booking.setTickets(new ArrayList<>());
            when(bookingRepository.findById(anyString())).thenReturn(Optional.of(booking));
            when(qrCodeService.generateQRCodeImage(anyString(), anyInt(), anyInt())).thenReturn(new byte[]{1,2,3});
            doNothing().when(emailService).sendEmailWithAttachment(anyString(), anyString(), anyString(), any(), anyString());
            ResponseObject resp = bookingService.generateAndEmailQRCode("BID123");
            assertEquals(200, resp.getStatusCode());
            assertTrue(resp.getMessage().contains("QR code generated and sent to your email successfully"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void generateAndEmailQRCode_EmailException() {
        try {
            Booking booking = new Booking();
            booking.setStatus(BookingStatus.PAID);
            User user = new User();
            user.setFullName("Test User");
            user.setEmail("test@example.com");
            booking.setUser(user);
            booking.setBookingId("BID123");
            booking.setTickets(new ArrayList<>());
            when(bookingRepository.findById(anyString())).thenReturn(Optional.of(booking));
            when(qrCodeService.generateQRCodeImage(anyString(), anyInt(), anyInt())).thenReturn(new byte[]{1,2,3});
            doThrow(new RuntimeException("Mail error")).when(emailService).sendEmailWithAttachment(anyString(), anyString(), anyString(), any(), anyString());
            assertThrows(RuntimeException.class, () -> bookingService.generateAndEmailQRCode("BID123"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void getMyBookingsByUsername_UserNotFound() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> bookingService.getMyBookingsByUsername("notfound"));
    }

    @Test
    void getMyBookingsByUsername_BookingWithTicketsAndFood() {
        User user = new User();
        user.setUserId(1L);
        user.setEmail("test@example.com");
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        Booking booking = new Booking();
        booking.setBookingId("B1");
        booking.setStatus(BookingStatus.PAID);
        booking.setBookingDate(LocalDateTime.now());
        Ticket ticket = new Ticket();
        Seat seat = new Seat();
        seat.setSeatNumber("A1");
        ticket.setSeat(seat);
        ShowtimeDetail showtimeDetail = new ShowtimeDetail();
        showtimeDetail.setShowtimeDetailId(1L);
        showtimeDetail.setShowtime(new Showtime());
        showtimeDetail.getShowtime().setMovie(new Movie());
        showtimeDetail.getShowtime().getMovie().setMovieId(100L);
        showtimeDetail.getShowtime().getMovie().setTitle("Movie1");
        CinemaRoom room = new CinemaRoom();
        room.setCinemaRoomId(10L);
        showtimeDetail.getShowtime().setCinemaRoom(room);
        ticket.setShowtimeDetail(showtimeDetail);
        booking.setTickets(List.of(ticket));
        // Food
        BookingFoodItem foodItem = new BookingFoodItem();
        FoodItem food = new FoodItem();
        food.setName("Popcorn");
        foodItem.setFoodItem(food);
        foodItem.setQuantity(2);
        booking.setFoodItems(List.of(foodItem));
        BookingFoodCombo foodCombo = new BookingFoodCombo();
        FoodCombo combo = new FoodCombo();
        combo.setName("Combo1");
        foodCombo.setCombo(combo);
        foodCombo.setQuantity(1);
        booking.setFoodCombos(List.of(foodCombo));
        booking.setTotalPrice(BigDecimal.valueOf(100000));
        when(bookingRepository.findAllByUser(any())).thenReturn(List.of(booking));
        ResponseObject resp = bookingService.getMyBookingsByUsername("user1");
        assertEquals(200, resp.getStatusCode());
        assertTrue(resp.getMessage().contains("Lấy danh sách booking thành công"));
    }

    @Test
    void getMyBookingsByUsername_BookingNoTicketsNoFood() {
        User user = new User();
        user.setUserId(2L);
        user.setEmail("test@example.com");
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        Booking booking = new Booking();
        booking.setBookingId("B2");
        booking.setStatus(BookingStatus.PAID);
        booking.setBookingDate(LocalDateTime.now());
        booking.setTickets(new ArrayList<>());
        booking.setFoodItems(new ArrayList<>());
        booking.setFoodCombos(new ArrayList<>());
        booking.setTotalPrice(BigDecimal.valueOf(50000));
        when(bookingRepository.findAllByUser(any())).thenReturn(List.of(booking));
        ResponseObject resp = bookingService.getMyBookingsByUsername("user2");
        assertEquals(200, resp.getStatusCode());
    }

    @Test
    void getMyBookingsByUsername_BookingWithPointsPromotionCoupon() {
        User user = new User();
        user.setUserId(3L);
        user.setEmail("test@example.com");
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        Booking booking = new Booking();
        booking.setBookingId("B3");
        booking.setStatus(BookingStatus.PAID);
        booking.setBookingDate(LocalDateTime.now());
        booking.setTickets(new ArrayList<>());
        booking.setFoodItems(new ArrayList<>());
        booking.setFoodCombos(new ArrayList<>());
        booking.setTotalPrice(BigDecimal.valueOf(70000));
        booking.setPointsUsed(10);
        Promotion promo = new Promotion();
        promo.setDiscountType(com.group5.movietheater.enums.DiscountType.PERCENTAGE);
        promo.setDiscountValue(BigDecimal.valueOf(10));
        booking.setPromotion(promo);
        Coupon coupon = new Coupon();
        coupon.setCode("COUPON1");
        coupon.setDiscountValue(BigDecimal.valueOf(5));
        booking.setCoupon(coupon);
        when(bookingRepository.findAllByUser(any())).thenReturn(List.of(booking));
        ResponseObject resp = bookingService.getMyBookingsByUsername("user3");
        assertEquals(200, resp.getStatusCode());
    }

    @Test
    void getApplicablePromotionsForPendingBooking_NoPendingBooking() {
        User user = new User();
        user.setEmail("test@example.com");
        when(bookingRepository.findTopByUserAndStatusOrderByBookingDateDesc(any(), any())).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> bookingService.getApplicablePromotionsForPendingBooking(user, null));
    }

    @Test
    void getApplicablePromotionsForPendingBooking_ValidPromotionForMember() {
        User user = new User();
        user.setEmail("test@example.com");
        Role memberRole = new Role();
        memberRole.setName("MEMBER");
        user.setRoles(Set.of(memberRole));
        LoyaltyTier tier = new LoyaltyTier();
        tier.setRankLevel(2);
        CustomerLoyalty loyalty = new CustomerLoyalty();
        loyalty.setCurrentTier(tier);
        user.setCustomerLoyalty(loyalty);
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.PENDING);
        booking.setTickets(new ArrayList<>());
        booking.setFoodItems(new ArrayList<>());
        booking.setFoodCombos(new ArrayList<>());
        when(bookingRepository.findTopByUserAndStatusOrderByBookingDateDesc(any(), any())).thenReturn(Optional.of(booking));
        Promotion promo = new Promotion();
        promo.setPromotionId(1L);
        promo.setTitle("Promo1");
        promo.setDescription("desc");
        promo.setDiscountValue(BigDecimal.valueOf(10));
        promo.setDiscountType(com.group5.movietheater.enums.DiscountType.PERCENTAGE);
        promo.setMinimumOrderValue(BigDecimal.valueOf(0));
        promo.setStartDate(LocalDateTime.now().minusDays(1));
        promo.setEndDate(LocalDateTime.now().plusDays(1));
        LoyaltyTier requiredTier = new LoyaltyTier();
        requiredTier.setRankLevel(1);
        requiredTier.setTierName("Silver");
        promo.setRequiredLoyaltyTier(requiredTier);
        when(promotionRepository.findByStatusTrue()).thenReturn(List.of(promo));
        var resp = bookingService.getApplicablePromotionsForPendingBooking(user, null);
        assertEquals(200, resp.getBody().getStatusCode());
    }

    @Test
    void getApplicablePromotionsForPendingBooking_PromotionNotInDate() {
        User user = new User();
        user.setEmail("test@example.com");
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.PENDING);
        booking.setTickets(new ArrayList<>());
        booking.setFoodItems(new ArrayList<>());
        booking.setFoodCombos(new ArrayList<>());
        when(bookingRepository.findTopByUserAndStatusOrderByBookingDateDesc(any(), any())).thenReturn(Optional.of(booking));
        Promotion promo = new Promotion();
        promo.setPromotionId(2L);
        promo.setTitle("Promo2");
        promo.setDescription("desc");
        promo.setDiscountValue(BigDecimal.valueOf(10));
        promo.setDiscountType(com.group5.movietheater.enums.DiscountType.PERCENTAGE);
        promo.setMinimumOrderValue(BigDecimal.valueOf(0));
        promo.setStartDate(LocalDateTime.now().plusDays(1)); // Not started yet
        promo.setEndDate(LocalDateTime.now().plusDays(2));
        when(promotionRepository.findByStatusTrue()).thenReturn(List.of(promo));
        var resp = bookingService.getApplicablePromotionsForPendingBooking(user, null);
        assertEquals(200, resp.getBody().getStatusCode());
        var data = (Map<?,?>) resp.getBody().getData();
        assertEquals(0, data.get("total"));
    }

    @Test
    void getApplicablePromotionsForPendingBooking_PromotionNotEnoughMinValue() {
        User user = new User();
        user.setEmail("test@example.com");
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.PENDING);
        booking.setTickets(new ArrayList<>());
        booking.setFoodItems(new ArrayList<>());
        booking.setFoodCombos(new ArrayList<>());
        when(bookingRepository.findTopByUserAndStatusOrderByBookingDateDesc(any(), any())).thenReturn(Optional.of(booking));
        Promotion promo = new Promotion();
        promo.setPromotionId(3L);
        promo.setTitle("Promo3");
        promo.setDescription("desc");
        promo.setDiscountValue(BigDecimal.valueOf(10));
        promo.setDiscountType(com.group5.movietheater.enums.DiscountType.PERCENTAGE);
        promo.setMinimumOrderValue(BigDecimal.valueOf(1000000)); // Too high
        promo.setStartDate(LocalDateTime.now().minusDays(1));
        promo.setEndDate(LocalDateTime.now().plusDays(1));
        when(promotionRepository.findByStatusTrue()).thenReturn(List.of(promo));
        var resp = bookingService.getApplicablePromotionsForPendingBooking(user, null);
        assertEquals(200, resp.getBody().getStatusCode());
        var data = (Map<?,?>) resp.getBody().getData();
        assertEquals(0, data.get("total"));
    }

    @Test
    void getApplicablePromotionsForPendingBooking_PromotionRequiredTierNonMember() {
        User user = new User();
        user.setEmail("test@example.com");
        user.setRoles(Set.of()); // Not a member
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.PENDING);
        booking.setTickets(new ArrayList<>());
        booking.setFoodItems(new ArrayList<>());
        booking.setFoodCombos(new ArrayList<>());
        when(bookingRepository.findTopByUserAndStatusOrderByBookingDateDesc(any(), any())).thenReturn(Optional.of(booking));
        Promotion promo = new Promotion();
        promo.setPromotionId(4L);
        promo.setTitle("Promo4");
        promo.setDescription("desc");
        promo.setDiscountValue(BigDecimal.valueOf(10));
        promo.setDiscountType(com.group5.movietheater.enums.DiscountType.PERCENTAGE);
        promo.setMinimumOrderValue(BigDecimal.valueOf(0));
        promo.setStartDate(LocalDateTime.now().minusDays(1));
        promo.setEndDate(LocalDateTime.now().plusDays(1));
        LoyaltyTier requiredTier = new LoyaltyTier();
        requiredTier.setRankLevel(1);
        requiredTier.setTierName("Silver");
        promo.setRequiredLoyaltyTier(requiredTier);
        when(promotionRepository.findByStatusTrue()).thenReturn(List.of(promo));
        var resp = bookingService.getApplicablePromotionsForPendingBooking(user, null);
        assertEquals(200, resp.getBody().getStatusCode());
        var data = (Map<?,?>) resp.getBody().getData();
        assertEquals(0, data.get("total"));
    }

    @Test
    void getApplicablePromotionsForPendingBooking_PromotionNoRequiredTierNonMember() {
        User user = new User();
        user.setEmail("test@example.com");
        user.setRoles(Set.of()); // Not a member
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.PENDING);
        booking.setTickets(new ArrayList<>());
        booking.setFoodItems(new ArrayList<>());
        booking.setFoodCombos(new ArrayList<>());
        when(bookingRepository.findTopByUserAndStatusOrderByBookingDateDesc(any(), any())).thenReturn(Optional.of(booking));
        Promotion promo = new Promotion();
        promo.setPromotionId(5L);
        promo.setTitle("Promo5");
        promo.setDescription("desc");
        promo.setDiscountValue(BigDecimal.valueOf(10));
        promo.setDiscountType(com.group5.movietheater.enums.DiscountType.PERCENTAGE);
        promo.setMinimumOrderValue(BigDecimal.valueOf(0));
        promo.setStartDate(LocalDateTime.now().minusDays(1));
        promo.setEndDate(LocalDateTime.now().plusDays(1));
        promo.setRequiredLoyaltyTier(null);
        when(promotionRepository.findByStatusTrue()).thenReturn(List.of(promo));
        var resp = bookingService.getApplicablePromotionsForPendingBooking(user, null);
        assertEquals(200, resp.getBody().getStatusCode());
        var data = (Map<?,?>) resp.getBody().getData();
        assertEquals(1, data.get("total"));
    }

    @Test
    void validateCoupon_Disabled() throws Exception {
        Coupon coupon = new Coupon();
        coupon.setStatus(false);
        var method = BookingServiceImpl.class.getDeclaredMethod("validateCoupon", Coupon.class);
        method.setAccessible(true);
        InvocationTargetException ex = assertThrows(InvocationTargetException.class, () -> method.invoke(bookingService, coupon));
        assertTrue(ex.getCause() instanceof BadRequestException);
        assertTrue(ex.getCause().getMessage().contains("Coupon đã bị vô hiệu hóa"));
    }

    @Test
    void validateCoupon_Expired() throws Exception {
        Coupon coupon = new Coupon();
        coupon.setStatus(true);
        coupon.setExpirationDate(LocalDateTime.now().minusDays(1));
        var method = BookingServiceImpl.class.getDeclaredMethod("validateCoupon", Coupon.class);
        method.setAccessible(true);
        InvocationTargetException ex = assertThrows(InvocationTargetException.class, () -> method.invoke(bookingService, coupon));
        assertTrue(ex.getCause() instanceof BadRequestException);
        assertTrue(ex.getCause().getMessage().contains("Coupon đã hết hạn"));
    }

    @Test
    void validateCoupon_UsageLimit() throws Exception {
        Coupon coupon = new Coupon();
        coupon.setStatus(true);
        coupon.setExpirationDate(LocalDateTime.now().plusDays(1));
        coupon.setUsageLimit(5);
        coupon.setUsageCount(5);
        var method = BookingServiceImpl.class.getDeclaredMethod("validateCoupon", Coupon.class);
        method.setAccessible(true);
        InvocationTargetException ex = assertThrows(InvocationTargetException.class, () -> method.invoke(bookingService, coupon));
        assertTrue(ex.getCause() instanceof BadRequestException);
        assertTrue(ex.getCause().getMessage().contains("Coupon đã hết lượt sử dụng"));
    }

    @Test
    void validateCoupon_Valid() throws Exception {
        Coupon coupon = new Coupon();
        coupon.setStatus(true);
        coupon.setExpirationDate(LocalDateTime.now().plusDays(1));
        coupon.setUsageLimit(10);
        coupon.setUsageCount(2);
        var method = BookingServiceImpl.class.getDeclaredMethod("validateCoupon", Coupon.class);
        method.setAccessible(true);
        assertDoesNotThrow(() -> method.invoke(bookingService, coupon));
    }

    @Test
    void applyDiscounts_PromotionIdNull_CouponCodeNull() throws Exception {
        var method = BookingServiceImpl.class.getDeclaredMethod("applyDiscounts", Long.class, String.class);
        method.setAccessible(true);
        assertDoesNotThrow(() -> method.invoke(bookingService, null, null));
    }

    @Test
    void applyDiscounts_PromotionNotFound() throws Exception {
        when(promotionRepository.findById(anyLong())).thenReturn(Optional.empty());
        var method = BookingServiceImpl.class.getDeclaredMethod("applyDiscounts", Long.class, String.class);
        method.setAccessible(true);
        InvocationTargetException ex = assertThrows(InvocationTargetException.class, () -> method.invoke(bookingService, 1L, null));
        assertTrue(ex.getCause() instanceof ResourceNotFoundException);
        assertTrue(ex.getCause().getMessage().contains("Không tìm thấy khuyến mãi"));
    }

    @Test
    void applyDiscounts_CouponNotFound() throws Exception {
        when(couponRepository.findByCode(anyString())).thenReturn(Optional.empty());
        var method = BookingServiceImpl.class.getDeclaredMethod("applyDiscounts", Long.class, String.class);
        method.setAccessible(true);
        InvocationTargetException ex = assertThrows(InvocationTargetException.class, () -> method.invoke(bookingService, null, "CODE"));
        assertTrue(ex.getCause() instanceof ResourceNotFoundException);
        assertTrue(ex.getCause().getMessage().contains("Không tìm thấy coupon"));
    }

    @Test
    void applyDiscounts_BothPromotionAndCoupon() throws Exception {
        Promotion promo = new Promotion();
        when(promotionRepository.findById(anyLong())).thenReturn(Optional.of(promo));
        Coupon coupon = new Coupon();
        coupon.setStatus(true);
        coupon.setExpirationDate(LocalDateTime.now().plusDays(1));
        coupon.setUsageLimit(10);
        coupon.setUsageCount(2);
        when(couponRepository.findByCode(anyString())).thenReturn(Optional.of(coupon));
        var method = BookingServiceImpl.class.getDeclaredMethod("applyDiscounts", Long.class, String.class);
        method.setAccessible(true);
        InvocationTargetException ex = assertThrows(InvocationTargetException.class, () -> method.invoke(bookingService, 1L, "CODE"));
        assertTrue(ex.getCause() instanceof BadRequestException);
        assertTrue(ex.getCause().getMessage().contains("Chỉ được áp dụng 1 loại giảm giá"));
    }

    @Test
    void applyDiscounts_ValidPromotion() throws Exception {
        Promotion promo = new Promotion();
        when(promotionRepository.findById(anyLong())).thenReturn(Optional.of(promo));
        var method = BookingServiceImpl.class.getDeclaredMethod("applyDiscounts", Long.class, String.class);
        method.setAccessible(true);
        Object result = method.invoke(bookingService, 1L, null);
        assertNotNull(result);
    }

    @Test
    void applyDiscounts_ValidCoupon() throws Exception {
        Coupon coupon = new Coupon();
        coupon.setStatus(true);
        coupon.setExpirationDate(LocalDateTime.now().plusDays(1));
        coupon.setUsageLimit(10);
        coupon.setUsageCount(2);
        when(couponRepository.findByCode(anyString())).thenReturn(Optional.of(coupon));
        var method = BookingServiceImpl.class.getDeclaredMethod("applyDiscounts", Long.class, String.class);
        method.setAccessible(true);
        Object result = method.invoke(bookingService, null, "CODE");
        assertNotNull(result);
    }

    @Test
    void handleSuccessfulPayment_BookingNotFound() {
        when(bookingRepository.findById(anyString())).thenReturn(Optional.empty());
        // Không throw exception ra ngoài
        assertDoesNotThrow(() -> bookingService.handleSuccessfulPayment("notfound"));
    }

    @Test
    void handleSuccessfulPayment_BookingPaidOnline() throws Exception {
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.PAID);
        booking.setChannel(com.group5.movietheater.enums.BookingChannel.ONLINE);
        User user = new User();
        user.setFullName("Test User");
        user.setEmail("test@example.com");
        booking.setUser(user);
        when(bookingRepository.findById(anyString())).thenReturn(Optional.of(booking));
        doNothing().when(emailService).sendEmailWithAttachment(anyString(), anyString(), anyString(), any(), anyString());
        when(qrCodeService.generateQRCodeImage(anyString(), anyInt(), anyInt())).thenReturn(new byte[]{1,2,3});
        assertDoesNotThrow(() -> bookingService.handleSuccessfulPayment("BID123"));
    }

    @Test
    void handleSuccessfulPayment_BookingPaidOffline() {
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.PAID);
        booking.setChannel(com.group5.movietheater.enums.BookingChannel.OFFLINE);
        when(bookingRepository.findById(anyString())).thenReturn(Optional.of(booking));
        assertDoesNotThrow(() -> bookingService.handleSuccessfulPayment("BID124"));
    }

    @Test
    void handleSuccessfulPayment_BookingNotPaid() {
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.PENDING);
        booking.setChannel(com.group5.movietheater.enums.BookingChannel.ONLINE);
        when(bookingRepository.findById(anyString())).thenReturn(Optional.of(booking));
        assertDoesNotThrow(() -> bookingService.handleSuccessfulPayment("BID125"));
    }

    @Test
    void handleSuccessfulPayment_EmailException() throws Exception {
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.PAID);
        booking.setChannel(com.group5.movietheater.enums.BookingChannel.ONLINE);
        User user = new User();
        user.setFullName("Test User");
        user.setEmail("test@example.com");
        booking.setUser(user);
        when(bookingRepository.findById(anyString())).thenReturn(Optional.of(booking));
        doThrow(new RuntimeException("Mail error")).when(emailService).sendEmailWithAttachment(anyString(), anyString(), anyString(), any(), anyString());
        when(qrCodeService.generateQRCodeImage(anyString(), anyInt(), anyInt())).thenReturn(new byte[]{1,2,3});
        assertDoesNotThrow(() -> bookingService.handleSuccessfulPayment("BID126"));
    }

    @Test
    void buildTicketInfo_WithTickets() throws Exception {
        Booking booking = new Booking();
        booking.setBookingId("B12");
        booking.setStatus(BookingStatus.PAID);
        booking.setBookingDate(LocalDateTime.now());
        Ticket ticket = new Ticket();
        Seat seat = new Seat();
        seat.setSeatNumber("A2");
        ticket.setSeat(seat);
        ShowtimeDetail showtimeDetail = new ShowtimeDetail();
        showtimeDetail.setShowtime(new Showtime());
        showtimeDetail.getShowtime().setMovie(new Movie());
        showtimeDetail.getShowtime().getMovie().setTitle("Movie2");
        CinemaRoom room = new CinemaRoom();
        room.setRoomName("Room 2");
        showtimeDetail.getShowtime().setCinemaRoom(room);
        ticket.setShowtimeDetail(showtimeDetail);
        booking.setTickets(List.of(ticket));
        var method = BookingServiceImpl.class.getDeclaredMethod("buildTicketInfo", Booking.class);
        method.setAccessible(true);
        Map<?,?> info = (Map<?,?>) method.invoke(bookingService, booking);
        assertEquals("B12", info.get("bookingId"));
        assertEquals(BookingStatus.PAID, info.get("status"));
        assertEquals("Movie2", info.get("movie"));
        assertEquals("Room 2", info.get("room"));
        assertTrue(((List<?>) info.get("seats")).contains("A2"));
    }

    @Test
    void buildTicketInfo_NoTickets() throws Exception {
        Booking booking = new Booking();
        booking.setBookingId("B13");
        booking.setStatus(BookingStatus.PAID);
        booking.setBookingDate(LocalDateTime.now());
        booking.setTickets(new ArrayList<>());
        var method = BookingServiceImpl.class.getDeclaredMethod("buildTicketInfo", Booking.class);
        method.setAccessible(true);
        Map<?,?> info = (Map<?,?>) method.invoke(bookingService, booking);
        assertEquals("B13", info.get("bookingId"));
        assertEquals(BookingStatus.PAID, info.get("status"));
        assertTrue(((List<?>) info.get("seats")).isEmpty());
        assertNull(info.get("movie"));
        assertNull(info.get("room"));
    }

    @Test
    void calculateBookingTotalWithPromotion_WithPromotion() {
        try {
            Booking booking = new Booking();
            Ticket ticket = new Ticket();
            ShowtimeDetail showtimeDetail = new ShowtimeDetail();
            showtimeDetail.setBasePrice(BigDecimal.valueOf(100000));
            ticket.setShowtimeDetail(showtimeDetail);
            Seat seat = new Seat();
            seat.setType(SeatType.NORMAL);
            ticket.setSeat(seat);
            booking.setTickets(List.of(ticket));
            Promotion promo = new Promotion();
            promo.setDiscountType(com.group5.movietheater.enums.DiscountType.PERCENTAGE);
            promo.setDiscountValue(BigDecimal.valueOf(10));
            var method = BookingServiceImpl.class.getDeclaredMethod("calculateBookingTotalWithPromotion", Booking.class, Promotion.class);
            method.setAccessible(true);
            BigDecimal result = (BigDecimal) method.invoke(bookingService, booking, promo);
            assertEquals(BigDecimal.valueOf(90000), result);
        } catch (Exception e) {
            fail(e);
        }
    }

    @Test
    void calculateBookingTotalWithPromotion_NoPromotion() {
        try {
            Booking booking = new Booking();
            Ticket ticket = new Ticket();
            ShowtimeDetail showtimeDetail = new ShowtimeDetail();
            showtimeDetail.setBasePrice(BigDecimal.valueOf(100000));
            ticket.setShowtimeDetail(showtimeDetail);
            Seat seat = new Seat();
            seat.setType(SeatType.NORMAL);
            ticket.setSeat(seat);
            booking.setTickets(List.of(ticket));
            var method = BookingServiceImpl.class.getDeclaredMethod("calculateBookingTotalWithPromotion", Booking.class, Promotion.class);
            method.setAccessible(true);
            BigDecimal result = (BigDecimal) method.invoke(bookingService, booking, null);
            assertEquals(BigDecimal.valueOf(100000), result);
        } catch (Exception e) {
            fail(e);
        }
    }

    @Test
    void applyPromotionDiscount_Valid() {
        try {
            Promotion promo = new Promotion();
            promo.setDiscountType(com.group5.movietheater.enums.DiscountType.PERCENTAGE);
            promo.setDiscountValue(BigDecimal.valueOf(10));
            var method = BookingServiceImpl.class.getDeclaredMethod("applyPromotionDiscount", BigDecimal.class, Promotion.class);
            method.setAccessible(true);
            BigDecimal result = (BigDecimal) method.invoke(bookingService, BigDecimal.valueOf(100000), promo);
            assertEquals(0, result.compareTo(BigDecimal.valueOf(10000)));
        } catch (Exception e) {
            fail(e);
        }
    }

    @Test
    void applyCouponDiscount_Valid() {
        try {
            Coupon coupon = new Coupon();
            coupon.setDiscountValue(BigDecimal.valueOf(5));
            var method = BookingServiceImpl.class.getDeclaredMethod("applyCouponDiscount", BigDecimal.class, Coupon.class);
            method.setAccessible(true);
            BigDecimal result = (BigDecimal) method.invoke(bookingService, BigDecimal.valueOf(100000), coupon);
            assertEquals(0, result.compareTo(BigDecimal.valueOf(5000)));
        } catch (Exception e) {
            fail(e);
        }
    }

    @Test
    void applyPromotionDiscount_NullPromotion() {
        try {
            var method = BookingServiceImpl.class.getDeclaredMethod("applyPromotionDiscount", BigDecimal.class, Promotion.class);
            method.setAccessible(true);
            InvocationTargetException ex = assertThrows(InvocationTargetException.class, () -> method.invoke(bookingService, BigDecimal.valueOf(100000), null));
            assertTrue(ex.getCause() instanceof NullPointerException);
        } catch (Exception e) {
            fail(e);
        }
    }

    @Test
    void applyCouponDiscount_NullCoupon() {
        try {
            var method = BookingServiceImpl.class.getDeclaredMethod("applyCouponDiscount", BigDecimal.class, Coupon.class);
            method.setAccessible(true);
            InvocationTargetException ex = assertThrows(InvocationTargetException.class, () -> method.invoke(bookingService, BigDecimal.valueOf(100000), null));
            assertTrue(ex.getCause() instanceof NullPointerException);
        } catch (Exception e) {
            fail(e);
        }
    }

    @Test
    void processCustomerInfo_UserFullInfo() {
        try {
            User user = new User();
            user.setFullName("Test User");
            user.setPhone("0123456789");
            user.setEmail("test@example.com");
            var method = BookingServiceImpl.class.getDeclaredMethod("processCustomerInfo", User.class, String.class);
            method.setAccessible(true);
            Object result = method.invoke(bookingService, user, "email");
            assertTrue(result instanceof com.group5.movietheater.dto.internal.BookingCustomerInfo);
            com.group5.movietheater.dto.internal.BookingCustomerInfo info = (com.group5.movietheater.dto.internal.BookingCustomerInfo) result;
            assertEquals("Test User", info.getCustomer().getFullName());
            assertEquals("0123456789", info.getCustomer().getPhone());
            assertEquals("test@example.com", info.getCustomer().getEmail());
        } catch (Exception e) {
            fail(e);
        }
    }

    @Test
    void processCustomerInfo_UserNull() {
        try {
            var method = BookingServiceImpl.class.getDeclaredMethod("processCustomerInfo", User.class, String.class);
            method.setAccessible(true);
            InvocationTargetException ex = assertThrows(InvocationTargetException.class, () -> method.invoke(bookingService, null, ""));
            assertTrue(ex.getCause() instanceof NullPointerException);
        } catch (Exception e) {
            fail(e);
        }
    }

    @Test
    void ExpiredBookings_ReturnsExpired() {
        Booking expired = new Booking();
        expired.setBookingId("B1");
        expired.setConfirmExpiryTime(LocalDateTime.now().minusMinutes(10));
        expired.setStatus(BookingStatus.PENDING);
        bookingService.ExpiredBookings();
    }

    @Test
    void generateQRCodeImage_BookingNotFound() {
        when(bookingRepository.findById(anyString())).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> bookingService.generateQRCodeImage("notfound"));
    }

    @Test
    void generateQRCodeImage_BookingNotPaid() {
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.PENDING);
        when(bookingRepository.findById(anyString())).thenReturn(Optional.of(booking));
        assertThrows(BadRequestException.class, () -> bookingService.generateQRCodeImage("bid"));
    }
}
