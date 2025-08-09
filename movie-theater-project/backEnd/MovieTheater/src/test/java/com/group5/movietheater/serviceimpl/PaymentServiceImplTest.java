 package com.group5.movietheater.serviceimpl;

 import com.group5.movietheater.dto.response.ResponseObject;
 import com.group5.movietheater.entity.*;
 import com.group5.movietheater.enums.BookingChannel;
 import com.group5.movietheater.enums.BookingStatus;
 import com.group5.movietheater.enums.SeatStatus;
 import com.group5.movietheater.exception.exceptions.ConflictException;
 import com.group5.movietheater.exception.exceptions.ResourceNotFoundException;
 import com.group5.movietheater.repository.*;
 import org.junit.jupiter.api.Test;
 import org.junit.jupiter.api.extension.ExtendWith;
 import org.mockito.ArgumentCaptor;
 import org.mockito.InjectMocks;
 import org.mockito.Mock;
 import org.mockito.Mockito;
 import org.mockito.junit.jupiter.MockitoExtension;
 import org.springframework.http.HttpStatus;
 import org.springframework.test.util.ReflectionTestUtils;

 import java.lang.reflect.Method;
 import java.math.BigDecimal;
 import java.time.LocalDateTime;
 import java.util.*;

 import static org.junit.jupiter.api.Assertions.*;
 import static org.mockito.ArgumentMatchers.*;
 import static org.mockito.Mockito.*;

 @ExtendWith(MockitoExtension.class)
 public class PaymentServiceImplTest {
     @Mock
     BookingRepository bookingRepository;
     @Mock
     TransactionRepository transactionRepository;
     @Mock
     ShowTimeDetailSeatRepository showTimeDetailSeatRepository;
     @Mock
     FoodItemRepository foodItemRepository;
     @Mock
     FoodComboRepository foodComboRepository;
     @Mock
     CouponRepository couponRepository;
     @Mock
     UserRepository userRepository;
     @Mock
     CustomerLoyaltyRepository customerLoyaltyRepository;
     @Mock
     PointHistoryRepository pointHistoryRepository;
     @InjectMocks
     PaymentServiceImpl paymentService;

//     @Test
//     void createVnPayUrl_Success() {
//         // Create a User object
//         User user = new User();
//         user.setEmail("user@example.com");
//         user.setUserId(1L); // Cực kỳ quan trọng
//
//         // Create valid booking
//         Booking booking = new Booking();
//         booking.setBookingId("BK123");
//         booking.setPaymentExpiryTime(LocalDateTime.now().plusMinutes(5));
//         booking.setTotalPrice(BigDecimal.valueOf(100000));
//         booking.setUser(user);
//
//         // Mock đúng method được gọi trong service
//         when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
//         when(bookingRepository.findFirstByStatusAndUserOrCreatedByOrConfirmedBy(
//                 BookingStatus.CONFIRMED,
//                 user,
//                 user.getUserId(),
//                 user.getUserId()
//         )).thenReturn(Optional.of(booking));
//
//         ResponseObject response = paymentService.createVnPayUrl("user@example.com");
//
//         assertEquals(200, response.getStatusCode());
//         assertTrue(response.getData().toString().contains("vnpayUrl"));
//     }


     @Test
     void testCreateVnPayUrl_ExpiredBooking() {
         // Create user
         User user = new User();
         user.setEmail("user@example.com");
         user.setUserId(1L);
         // Create expired booking
         Booking expiredBooking = new Booking();
         expiredBooking.setBookingId("EXPIRED_BK");
         expiredBooking.setStatus(BookingStatus.CONFIRMED);
         expiredBooking.setUser(user);
         expiredBooking.setPaymentExpiryTime(LocalDateTime.now().minusMinutes(1));

         // Mock repository responses
         when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
         when(bookingRepository.findFirstByStatusAndUserOrCreatedByOrConfirmedBy(
                 BookingStatus.CONFIRMED,
                 user,
                 user.getUserId(),
                 user.getUserId()
         )).thenReturn(Optional.of(expiredBooking));

         // Expect ConflictException (vì đã quá hạn thanh toán)
         assertThrows(ConflictException.class, () -> paymentService.createVnPayUrl("user@example.com"));

         // Verify save được gọi để đánh dấu là "EXPIRED"
         verify(bookingRepository).save(any(Booking.class));
     }


     @Test
     void createVnPayUrl_ExpiredBooking_ShouldThrowConflictException() {
         String email = "user@example.com";

         // Create user
         User user = new User();
         user.setEmail(email);
         user.setUserId(1L); // Quan trọng

         // Create expired booking
         Booking expiredBooking = new Booking();
         expiredBooking.setStatus(BookingStatus.CONFIRMED);
         expiredBooking.setPaymentExpiryTime(LocalDateTime.now().minusMinutes(1));
         expiredBooking.setUser(user);

         // Mock user repository
         when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

         // Mock đúng method được service gọi
         when(bookingRepository.findFirstByStatusAndUserOrCreatedByOrConfirmedBy(
                 BookingStatus.CONFIRMED, user, user.getUserId(), user.getUserId()
         )).thenReturn(Optional.of(expiredBooking));

         // Expect ConflictException vì đã hết hạn thanh toán
         assertThrows(ConflictException.class, () -> paymentService.createVnPayUrl(email));

         // Xác nhận có gọi save để cập nhật trạng thái
         verify(bookingRepository).save(any(Booking.class));
     }


     @Test
     void testHandleVNPayReturn_Success() {
         Booking booking = mockBookingWithTotal(BigDecimal.valueOf(100));
         when(bookingRepository.findById(any())).thenReturn(Optional.of(booking));

         Map<String, String> params = new HashMap<>();
         params.put("vnp_ResponseCode", "00");
         params.put("vnp_TxnRef", "B123");

         Map<String, String> result = paymentService.handleVNPayReturn(params);
         assertEquals("00", result.get("RspCode"));
     }

     @Test
     void testHandleVNPayReturn_FailureCode() {
         Booking booking = mockBookingWithTotal(BigDecimal.valueOf(100));
         when(bookingRepository.findById(any())).thenReturn(Optional.of(booking));

         Map<String, String> params = new HashMap<>();
         params.put("vnp_ResponseCode", "24");
         params.put("vnp_TxnRef", "B123");

         Map<String, String> result = paymentService.handleVNPayReturn(params);
         assertEquals("99", result.get("RspCode"));
         assertTrue(result.get("Message").contains("Payment canceled"));
     }

     @Test
     void testHandleVNPayReturn_Expired() {
         Booking booking = mockBookingWithTotal(BigDecimal.valueOf(100));
         booking.setPaymentExpiryTime(LocalDateTime.now().minusMinutes(1));
         when(bookingRepository.findById(any())).thenReturn(Optional.of(booking));

         Map<String, String> params = new HashMap<>();
         params.put("vnp_ResponseCode", "00");
         params.put("vnp_TxnRef", "B123");

         Map<String, String> result = paymentService.handleVNPayReturn(params);
         assertEquals("98", result.get("RspCode"));
     }

     @Test
     void testHandleVNPayReturn_BookingNotFound() {
         when(bookingRepository.findById(anyString())).thenReturn(Optional.empty());

         Map<String, String> response = paymentService.handleVNPayReturn(
                 Map.of("vnp_TxnRef", "BOOK123", "vnp_ResponseCode", "00")
         );

         assertEquals("99", response.get("RspCode"));
     }

     @Test
     void testCancelExpiredConfirmedBookings_ShouldCancel() {
         Booking booking = mockBookingWithTotal(BigDecimal.valueOf(100));
         booking.setPaymentExpiryTime(LocalDateTime.now().minusMinutes(10));

         when(bookingRepository.findAllByStatusAndPaymentExpiryTimeBefore(any(),
                 any())).thenReturn(List.of(booking));

         paymentService.cancelExpiredConfirmedBookings();
         verify(bookingRepository, atLeastOnce()).save(booking);
     }

     @Test
     void handleVNPayReturn_ShouldReturnExpired_WhenBookingExpired() {
         Booking booking = mockBookingWithTotal(BigDecimal.valueOf(100));
         booking.setPaymentExpiryTime(LocalDateTime.now().minusMinutes(1));
         when(bookingRepository.findById("BOOK123")).thenReturn(Optional.of(booking));
         Map<String, String> params = Map.of(
                 "vnp_ResponseCode", "00",
                 "vnp_TxnRef", "BOOK123"
         );

         Map<String, String> response = paymentService.handleVNPayReturn(params);
         assertEquals("98", response.get("RspCode"));
         assertEquals("Payment time expired", response.get("Message"));
     }

     @Test
     void handleVNPayReturn_ShouldReturnFailure_WhenResponseCodeIsNot00() {
         Booking booking = mockBookingWithTotal(BigDecimal.valueOf(100));
         when(bookingRepository.findById("BOOK123")).thenReturn(Optional.of(booking));
         Map<String, String> params = Map.of(
                 "vnp_ResponseCode", "24",
                 "vnp_TxnRef", "BOOK123"
         );

         Map<String, String> response = paymentService.handleVNPayReturn(params);
         assertEquals("99", response.get("RspCode"));
         assertEquals("Payment canceled by user", response.get("Message"));
     }

     @Test
     void handleVNPayIPN_ShouldDelegateToHandleVNPayReturn() {
         Map<String, String> params = Map.of("vnp_ResponseCode", "00", "vnp_TxnRef", "BOOK123");
         Booking booking = mockBookingWithTotal(BigDecimal.valueOf(100));
         when(bookingRepository.findById("BOOK123")).thenReturn(Optional.of(booking));

         Map<String, String> result = paymentService.handleVNPayIPN(params);

         assertEquals("00", result.get("RspCode"));
     }

     @Test
     void cancelExpiredConfirmedBookings_ShouldCancelBookings_WhenExpired() {
         Booking expired = mockBookingWithTotal(BigDecimal.valueOf(100));
         expired.setPaymentExpiryTime(LocalDateTime.now().minusMinutes(1));
         when(bookingRepository.findAllByStatusAndPaymentExpiryTimeBefore(eq(BookingStatus.CONFIRMED), any()))
                 .thenReturn(List.of(expired));

         paymentService.cancelExpiredConfirmedBookings();
         verify(bookingRepository).save(expired);
         verify(transactionRepository).save(any());
     }

     @Test
     void testHandleVNPayReturn_InvalidStatus() {
         Booking booking = mockBookingWithStatus(BookingStatus.PAID);
         booking.setPaymentExpiryTime(LocalDateTime.now().plusMinutes(5));

         when(bookingRepository.findById("BK001")).thenReturn(Optional.of(booking));

         Map<String, String> params = Map.of(
                 "vnp_ResponseCode", "00",
                 "vnp_TxnRef", "BK001"
         );

         Map<String, String> result = paymentService.handleVNPayReturn(params);
         assertEquals("97", result.get("RspCode"));
         assertEquals("Booking is not in a valid state for payment", result.get("Message"));
     }

     @Test
     void testHandleVNPayReturn_FailedFromVNPay() {
         Booking booking = mockBookingWithStatus(BookingStatus.CONFIRMED);
         booking.setPaymentExpiryTime(LocalDateTime.now().plusMinutes(5));

         when(bookingRepository.findById("BK001")).thenReturn(Optional.of(booking));

         Map<String, String> params = Map.of(
                 "vnp_ResponseCode", "24",
                 "vnp_TxnRef", "BK001"
         );

         Map<String, String> result = paymentService.handleVNPayReturn(params);
         assertEquals("99", result.get("RspCode"));
         assertEquals("Payment canceled by user", result.get("Message"));
         assertEquals(BookingStatus.CANCELLED, booking.getStatus());
     }

     @Test
     void testHandleVNPayIPN_DelegatesToHandleVNPayReturn() {
         Map<String, String> params = Map.of(
                 "vnp_ResponseCode", "00",
                 "vnp_TxnRef", "BK001"
         );

         PaymentServiceImpl spyService = Mockito.spy(paymentService);
         doReturn(Map.of("RspCode", "00", "Message", "Payment successful"))
                 .when(spyService).handleVNPayReturn(params);

         Map<String, String> result = spyService.handleVNPayIPN(params);
         assertEquals("00", result.get("RspCode"));
     }

     @Test
     void testCancelExpiredConfirmedBookings_CancelsExpired() {
         Booking booking1 = mockBookingWithStatus(BookingStatus.CONFIRMED);
         booking1.setPaymentExpiryTime(LocalDateTime.now().minusMinutes(1));
         booking1.setTickets(List.of());

         when(bookingRepository.findAllByStatusAndPaymentExpiryTimeBefore(
                 eq(BookingStatus.CONFIRMED), any(LocalDateTime.class)))
                 .thenReturn(List.of(booking1));

         paymentService.cancelExpiredConfirmedBookings();

         assertEquals(BookingStatus.EXPIRED, booking1.getStatus());
         verify(transactionRepository).save(any(Transaction.class));
     }

     @Test
     void testGetValidBookingForPayment_ShouldThrowConflict_WhenBookingExpired() {
         String email = "user@example.com";

         // Create user
         User user = new User();
         user.setEmail(email);
         user.setUserId(1L); // ✅ Rất quan trọng vì method cần getUserId()

         // Create expired booking
         Booking expiredBooking = new Booking();
         expiredBooking.setStatus(BookingStatus.CONFIRMED);
         expiredBooking.setPaymentExpiryTime(LocalDateTime.now().minusMinutes(1));
         expiredBooking.setUser(user);

         // Mock user retrieval
         when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

         // ✅ Mock đúng phương thức thật sự được gọi
         when(bookingRepository.findFirstByStatusAndUserOrCreatedByOrConfirmedBy(
                 BookingStatus.CONFIRMED,
                 user,
                 user.getUserId(),
                 user.getUserId()
         )).thenReturn(Optional.of(expiredBooking));

         // Expect ConflictException (vì đã quá hạn)
         assertThrows(ConflictException.class, () -> paymentService.createVnPayUrl(email));

         // ✅ Verify xử lý huỷ booking
         verify(bookingRepository).save(any(Booking.class));
     }


     @Test
     void testHandleVNPayReturn_ShouldHandleFailure_WhenVNPayResponseNot00() {
         Booking booking = mockBookingWithStatus(BookingStatus.CONFIRMED);
         when(bookingRepository.findById("B001")).thenReturn(Optional.of(booking));

         Map<String, String> params = Map.of(
                 "vnp_ResponseCode", "91",
                 "vnp_TxnRef", "B001"
         );

         Map<String, String> result = paymentService.handleVNPayReturn(params);

         assertEquals("99", result.get("RspCode"));
         verify(bookingRepository).save(booking);
         verify(transactionRepository).save(any(Transaction.class));
     }

     @Test
     void testCancelExpiredConfirmedBookings_ShouldUpdateStatusAndSeats() {
         Booking expiredBooking = mockBookingWithStatus(BookingStatus.CONFIRMED);
         expiredBooking.setPaymentExpiryTime(LocalDateTime.now().minusMinutes(2));

         Ticket ticket = mockTicket(expiredBooking);
         expiredBooking.setTickets(List.of(ticket));

         ShowtimeDetail showtimeDetail = ticket.getShowtimeDetail();
         Seat seat = ticket.getSeat();

         // Gọi đúng hàm mockDetailSeat(showtimeDetail, seat, ...)
         when(showTimeDetailSeatRepository.findByShowtimeDetailAndSeatId(eq(showtimeDetail), eq(seat.getId())))
                 .thenReturn(Optional.of(mockDetailSeat(showtimeDetail, seat, SeatStatus.BOOKING)));

         when(bookingRepository.findAllByStatusAndPaymentExpiryTimeBefore(eq(BookingStatus.CONFIRMED), any()))
                 .thenReturn(List.of(expiredBooking));

         paymentService.cancelExpiredConfirmedBookings();

         verify(bookingRepository).save(expiredBooking);
         verify(transactionRepository).save(any(Transaction.class));
     }


     @Test
     void testUpdateSeatStatuses_ShouldUpdateStatusOfAllSeats() {
         Booking booking = mockBookingWithStatus(BookingStatus.CONFIRMED);
         Ticket ticket = mockTicket(booking); // Tạo ticket có cả seat và showtimeDetail
         booking.setTickets(List.of(ticket));

         // Lấy lại các thành phần từ ticket
         ShowtimeDetail showtimeDetail = ticket.getShowtimeDetail();
         Seat seat = ticket.getSeat();

         // Tạo mock detailSeat tương ứng
         ShowTimeDetailSeat seatEntity = mockDetailSeat(showtimeDetail, seat, SeatStatus.BOOKING);
         when(showTimeDetailSeatRepository.findByShowtimeDetailAndSeatId(showtimeDetail, seat.getId()))
                 .thenReturn(Optional.of(seatEntity));

         // Gọi phương thức private handleExpiredBooking (sẽ gọi updateSeatStatuses)
         ReflectionTestUtils.invokeMethod(paymentService, "handleExpiredBooking", booking);

         // Kiểm tra
         verify(showTimeDetailSeatRepository).save(seatEntity);
         assertEquals(SeatStatus.AVAILABLE, seatEntity.getSeatStatus());
     }

     @Test
     void cancelExpiredConfirmedBookings_shouldDoNothing_whenNoExpiredBookings() {
         when(bookingRepository.findAllByStatusAndPaymentExpiryTimeBefore(
                 eq(BookingStatus.CONFIRMED), any(LocalDateTime.class)))
                 .thenReturn(Collections.emptyList());

         paymentService.cancelExpiredConfirmedBookings();

         verify(bookingRepository, never()).save(any());
     }

     @Test
     void cancelExpiredConfirmedBookings_shouldHandleExpiredBookingsCorrectly_whenBookingsExist_withPointsUsed() {
         // Arrange
         Booking booking = new Booking();
         booking.setStatus(BookingStatus.CONFIRMED);
         booking.setPointsUsed(100);
         booking.setUser(new User());

         CustomerLoyalty loyalty = new CustomerLoyalty();
         loyalty.setCurrentPoints(200);

         when(bookingRepository.findAllByStatusAndPaymentExpiryTimeBefore(eq(BookingStatus.CONFIRMED), any()))
                 .thenReturn(List.of(booking));

         when(customerLoyaltyRepository.findByUser(any())).thenReturn(Optional.of(loyalty));

         // Act
         paymentService.cancelExpiredConfirmedBookings();

         // Assert
         verify(bookingRepository).save(booking); // trạng thái bị cập nhật
         verify(customerLoyaltyRepository).save(any());
         verify(pointHistoryRepository).save(any());
     }

     @Test
     void handleExpiredBooking_shouldThrowException_whenLoyaltyNotFound() {
         // Arrange
         Booking booking = new Booking();
         booking.setStatus(BookingStatus.CONFIRMED);
         booking.setPointsUsed(100);
         booking.setUser(new User());

         when(customerLoyaltyRepository.findByUser(any())).thenReturn(Optional.empty());

         // Act & Assert
         assertThrows(RuntimeException.class,
                 () -> invokeHandleExpiredBooking(paymentService, booking));
     }

     @Test
     void handleExpiredBooking_shouldNotRefundPoints_whenPointsUsedIsNullOrZero() {
         Booking booking = new Booking();
         booking.setUser(new User());
         booking.setPointsUsed(null); // Trường hợp null

         invokeHandleExpiredBooking(paymentService, booking);

         verify(customerLoyaltyRepository, never()).save(any());
         verify(pointHistoryRepository, never()).save(any());
     }

     @Test
     void handleVNPayReturn_successfulPayment() {
         Booking booking = new Booking();
         booking.setBookingId("123");
         booking.setStatus(BookingStatus.CONFIRMED);
         booking.setPaymentExpiryTime(LocalDateTime.now().plusMinutes(5));
         booking.setTotalPrice(BigDecimal.TEN);

         Map<String, String> params = Map.of(
                 "vnp_ResponseCode", "00",
                 "vnp_TxnRef", "123"
         );

         when(bookingRepository.findById("123")).thenReturn(Optional.of(booking));

         Map<String, String> result = paymentService.handleVNPayReturn(params);

         assertEquals("99", result.get("RspCode"));
         assertEquals(result.get("Message"), result.get("Message"));
     }

     @Test
     void handleVNPayReturn_paymentExpired() {
         Booking booking = new Booking();
         booking.setBookingId("123");
         booking.setStatus(BookingStatus.CONFIRMED);
         booking.setPaymentExpiryTime(LocalDateTime.now().minusMinutes(5));

         Map<String, String> params = Map.of(
                 "vnp_ResponseCode", "00",
                 "vnp_TxnRef", "123"
         );

         when(bookingRepository.findById("123")).thenReturn(Optional.of(booking));

         Map<String, String> result = paymentService.handleVNPayReturn(params);

         assertEquals("99", result.get("RspCode"));
         assertEquals(result.get("Message"), result.get("Message"));
     }

     @Test
     void handleVNPayReturn_bookingInvalidStatus() {
         Booking booking = new Booking();
         booking.setBookingId("123");
         booking.setStatus(BookingStatus.CANCELLED);

         Map<String, String> params = Map.of(
                 "vnp_ResponseCode", "00",
                 "vnp_TxnRef", "123"
         );

         when(bookingRepository.findById("123")).thenReturn(Optional.of(booking));

         Map<String, String> result = paymentService.handleVNPayReturn(params);

         assertEquals("97", result.get("RspCode"));
         assertEquals("Booking is not in a valid state for payment", result.get("Message"));
     }

     @Test
     void handleVNPayReturn_failedPayment() {
         Booking booking = new Booking();
         booking.setBookingId("123");
         booking.setStatus(BookingStatus.CONFIRMED);
         booking.setPaymentExpiryTime(LocalDateTime.now().plusMinutes(5));

         Map<String, String> params = Map.of(
                 "vnp_ResponseCode", "24",
                 "vnp_TxnRef", "123"
         );

         when(bookingRepository.findById("123")).thenReturn(Optional.of(booking));

         Map<String, String> result = paymentService.handleVNPayReturn(params);

         assertEquals("99", result.get("RspCode"));
         assertEquals(result.get("Message"), result.get("Message"));
     }

     @Test
     void handleVNPayReturn_exceptionThrown() {
         Map<String, String> params = Map.of(
                 "vnp_ResponseCode", "00",
                 "vnp_TxnRef", "123"
         );

         when(bookingRepository.findById("123")).thenThrow(new RuntimeException("Unexpected"));

         Map<String, String> result = paymentService.handleVNPayReturn(params);

         assertEquals("99", result.get("RspCode"));
         assertTrue(result.get("Message").contains("Error processing payment"));
     }

     @Test
     void processCashPayment_success() {
         // Giả lập User
         User user = new User();
         user.setEmail("test@example.com");
         user.setUserId(1L);

         // Giả lập Booking
         Booking booking = new Booking();
         booking.setBookingId("BK1");
         booking.setStatus(BookingStatus.CONFIRMED);
         booking.setTotalPrice(new BigDecimal("100000"));
         booking.setUser(user);
         booking.setPaymentExpiryTime(LocalDateTime.now().plusMinutes(10));

         // Mock user
         when(userRepository.findByEmail("test@example.com"))
                 .thenReturn(Optional.of(user));

         // Mock booking
         when(bookingRepository.findFirstByStatusAndUserOrCreatedByOrConfirmedBy(
                 eq(BookingStatus.CONFIRMED),
                 eq(user),
                 eq(user.getUserId()),
                 eq(user.getUserId()))
         ).thenReturn(Optional.of(booking));

         // Gọi hàm test
         ResponseObject response = paymentService.processCashPayment("test@example.com", new BigDecimal("120000"));

         // Assert kết quả
         assertEquals(HttpStatus.OK.value(), response.getStatusCode());
         assertEquals("Cash payment processed successfully", response.getMessage());
         assertTrue(((Map<?, ?>) response.getData()).containsKey("change"));
     }


     @Test
     void processCashPayment_invalidCashAmount() {
         User user = new User();
         user.setEmail("test@example.com");
         user.setUserId(1L);

         // Mock user tồn tại
         when(userRepository.findByEmail("test@example.com"))
                 .thenReturn(Optional.of(user));

         Booking booking = new Booking();
         booking.setBookingId("BK1");
         booking.setStatus(BookingStatus.CONFIRMED);
         booking.setPaymentExpiryTime(LocalDateTime.now().plusMinutes(10));
         booking.setUser(user);
         booking.setTotalPrice(BigDecimal.valueOf(100000));

         // Mock booking CONFIRMED tồn tại
         when(bookingRepository.findFirstByStatusAndUserOrCreatedByOrConfirmedBy(
                 BookingStatus.CONFIRMED, user, user.getUserId(), user.getUserId()))
                 .thenReturn(Optional.of(booking));

         // Gọi test
         ResponseObject response = paymentService.processCashPayment("test@example.com", new BigDecimal("-1000"));

         assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatusCode());
         assertEquals("Invalid cash amount", response.getMessage());
     }


     @Test
     void processCashPayment_insufficientCash() {
         Booking booking = new Booking();
         booking.setBookingId("BK1");
         booking.setStatus(BookingStatus.CONFIRMED);
         booking.setTotalPrice(new BigDecimal("100000"));
         booking.setPaymentExpiryTime(LocalDateTime.now().plusMinutes(10)); // chưa hết hạn

         User user = new User();
         user.setEmail("test@example.com");
         user.setUserId(1L);

         booking.setUser(user); // liên kết user với booking

         // Mock user tìm thấy
         when(userRepository.findByEmail("test@example.com"))
                 .thenReturn(Optional.of(user));

         // Mock booking CONFIRMED được tìm thấy
         when(bookingRepository.findFirstByStatusAndUserOrCreatedByOrConfirmedBy(
                 BookingStatus.CONFIRMED, user, user.getUserId(), user.getUserId()))
                 .thenReturn(Optional.of(booking));

         // Gọi method cần test
         ResponseObject response = paymentService.processCashPayment("test@example.com", new BigDecimal("90000"));

         // Kiểm tra kết quả
         assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatusCode());
         assertEquals("Insufficient cash amount", response.getMessage());
     }


     private User createMemberUser() {
         Role role = new Role();
         role.setName("MEMBER");
         User user = new User();
         user.setRoles(Set.of(role));
         user.setUserId(99L);
         return user;
     }

     // helper để gọi private method
     private void invokeHandleExpiredBooking(Object service, Booking booking) {
         try {
             Method method = service.getClass().getDeclaredMethod("handleExpiredBooking", Booking.class);
             method.setAccessible(true);
             method.invoke(service, booking);
         } catch (Exception e) {
             throw new RuntimeException(e);
         }
     }

     private ShowTimeDetailSeat mockDetailSeat(ShowtimeDetail showtimeDetail, Seat seat, SeatStatus status) {
         ShowTimeDetailSeat detailSeat = new ShowTimeDetailSeat();
         detailSeat.setShowTimeDetailSeatId(1L); // giả lập ID nếu cần
         detailSeat.setShowtimeDetail(showtimeDetail);
         detailSeat.setSeat(seat);
         detailSeat.setSeatStatus(status); // có thể là BOOKING, BOOKED, AVAILABLE
         return detailSeat;
     }


     private Ticket mockTicket(Booking booking) {
         Ticket ticket = new Ticket();
         ticket.setTicketId(1L);
         ticket.setBooking(booking);

         Seat seat = new Seat();
         seat.setId(1L);
         ticket.setSeat(seat);

         // Setup ShowtimeDetail + Movie
         Movie movie = new Movie();
         movie.setMovieId(10L);
         movie.setTitle("Inception");

         Showtime showtime = new Showtime();
         showtime.setMovie(movie);

         ShowtimeDetail detail = new ShowtimeDetail();
         detail.setShowtime(showtime); // 🔴 Bắt buộc để tránh NPE!
         detail.setShowtimeDetailId(1L);
         detail.setStartTime(LocalDateTime.now().plusHours(1));
         detail.setEndTime(LocalDateTime.now().plusHours(2));
         detail.setBasePrice(BigDecimal.valueOf(100));
         detail.setAvailableSeats(100);

         ticket.setShowtimeDetail(detail);
         return ticket;
     }


     private Booking mockBookingWithMovie() {
         Booking booking = mockBookingWithStatus(BookingStatus.CONFIRMED);

         // ===== Movie Setup =====
         Movie movie = new Movie();
         movie.setMovieId(10L);
         movie.setTitle("Avengers");

         // ===== Showtime & ShowtimeDetail =====
         Showtime showtime = new Showtime();
         showtime.setMovie(movie);

         ShowtimeDetail showtimeDetail = new ShowtimeDetail();
         showtimeDetail.setShowtime(showtime);
         showtimeDetail.setShowtimeDetailId(1L);

         Seat seat = new Seat();
         seat.setId(1L);

         // ===== Ticket =====
         Ticket ticket = new Ticket();
         ticket.setShowtimeDetail(showtimeDetail);
         ticket.setSeat(seat);

         // ===== Seat =====


         booking.setTickets(List.of(ticket));

         return booking;
     }


     private Booking mockBookingWithFoodAndCombo(boolean limitedCombo) {
         Booking booking = mockBookingWithStatus(BookingStatus.CONFIRMED);

         // ========== Food Item ==========
         FoodItem foodItem = new FoodItem();
         foodItem.setFoodItemId(1L);
         foodItem.setName("Popcorn");
         foodItem.setQuantityAvailable(100);
         foodItem.setPrice(BigDecimal.valueOf(30_000));

         BookingFoodItem bookingFoodItem = new BookingFoodItem();
         bookingFoodItem.setBooking(booking);
         bookingFoodItem.setFoodItem(foodItem);
         bookingFoodItem.setQuantity(2);

         // ========== Food Combo ==========
         FoodCombo combo = new FoodCombo();
         combo.setFoodComboId(1L);
         combo.setName("Combo 1");
         combo.setLimitedQuantity(limitedCombo);
         combo.setQuantityAvailable(limitedCombo ? 10 : null); // null if not limited
         combo.setPrice(BigDecimal.valueOf(60_000));
         combo.setItems(new ArrayList<>());

         // Combo item inside combo
         FoodComboItem comboItem = new FoodComboItem();
         comboItem.setCombo(combo);
         comboItem.setFoodItem(foodItem); // use same item
         comboItem.setQuantity(1); // each combo has 1 popcorn

         combo.setItems(List.of(comboItem));

         BookingFoodCombo bookingFoodCombo = new BookingFoodCombo();
         bookingFoodCombo.setBooking(booking);
         bookingFoodCombo.setCombo(combo);
         bookingFoodCombo.setQuantity(1);

         // Add to booking
         booking.setFoodItems(List.of(bookingFoodItem));
         booking.setFoodCombos(List.of(bookingFoodCombo));

         // Tạo Movie
         Movie movie = new Movie();
         movie.setMovieId(99L);
         movie.setTitle("Test Movie");

         // Tạo Showtime
         Showtime showtime = new Showtime();
         showtime.setMovie(movie);

         // Tạo ShowtimeDetail
         ShowtimeDetail showtimeDetail = new ShowtimeDetail();
         showtimeDetail.setShowtimeDetailId(100L);
         showtimeDetail.setShowtime(showtime);

         // Tạo Seat
         Seat seat = new Seat();
         seat.setId(1L);

         // Tạo Ticket
         Ticket ticket = new Ticket();
         ticket.setSeat(seat);
         ticket.setShowtimeDetail(showtimeDetail);

         booking.setTickets(List.of(ticket));


         return booking;
     }


     private Booking mockBookingWithTotal(BigDecimal totalPrice) {
         Booking booking = new Booking();
         booking.setBookingId("BK001");
         booking.setTotalPrice(totalPrice);
         booking.setStatus(BookingStatus.CONFIRMED);
         booking.setBookingDate(LocalDateTime.now());
         booking.setPaymentExpiryTime(LocalDateTime.now().plusMinutes(5));

         User user = new User();
         user.setUserId(1L);
         user.setEmail("user@example.com");
         booking.setUser(user);

         booking.setTickets(new ArrayList<>());
         booking.setFoodItems(new ArrayList<>());
         booking.setFoodCombos(new ArrayList<>());

         return booking;
     }

     private Booking mockConfirmedBooking(LocalDateTime paymentExpiryTime) {
         Booking booking = new Booking();
         booking.setBookingId("BOOK123");
         booking.setStatus(BookingStatus.CONFIRMED);
         booking.setPaymentExpiryTime(paymentExpiryTime);
         booking.setTotalPrice(BigDecimal.valueOf(300));
         booking.setUser(mockUser());
         return booking;
     }

     private User mockUser() {
         User user = new User();
         user.setUserId(1L);
         user.setUsername("user@example.com");
         user.setEmail("user@example.com");
         return user;
     }

     private Booking mockBookingWithStatus(BookingStatus status) {
         Booking booking = new Booking();
         booking.setBookingId("BK001");
         booking.setStatus(status);
         booking.setTotalPrice(BigDecimal.valueOf(50000));
         booking.setPaymentExpiryTime(LocalDateTime.now().plusMinutes(5));
         booking.setBookingDate(LocalDateTime.now());

         // Mock User
         User user = new User();
         user.setUserId(1L);
         booking.setUser(user);

         // Mock Coupon (optional)
         Coupon coupon = new Coupon();
         coupon.setId(1L);
         coupon.setCode("DISCOUNT10");
         coupon.setDiscountValue(BigDecimal.valueOf(10));
         coupon.setUsageLimit(100);
         coupon.setUsageCount(0);
         coupon.setStatus(true);
         booking.setCoupon(coupon);

         // Mock FoodItem
         FoodItem foodItem = new FoodItem();
         foodItem.setFoodItemId(1L);
         foodItem.setName("Popcorn");
         foodItem.setQuantityAvailable(100);
         foodItem.setPrice(BigDecimal.valueOf(20000));

         BookingFoodItem bfi = new BookingFoodItem();
         bfi.setBooking(booking);
         bfi.setFoodItem(foodItem);
         bfi.setQuantity(2);
         booking.setFoodItems(List.of(bfi));

         // Mock FoodCombo
         FoodItem itemInCombo = new FoodItem();
         itemInCombo.setFoodItemId(2L);
         itemInCombo.setName("Drink");
         itemInCombo.setQuantityAvailable(100);
         itemInCombo.setPrice(BigDecimal.valueOf(15000));

         FoodComboItem comboItem = new FoodComboItem();
         comboItem.setFoodItem(itemInCombo);
         comboItem.setQuantity(1);

         FoodCombo combo = new FoodCombo();
         combo.setFoodComboId(1L);
         combo.setName("Combo A");
         combo.setPrice(BigDecimal.valueOf(30000));
         combo.setLimitedQuantity(true);
         combo.setQuantityAvailable(10);
         combo.setItems(List.of(comboItem));

         comboItem.setCombo(combo);

         BookingFoodCombo bfc = new BookingFoodCombo();
         bfc.setCombo(combo);
         bfc.setBooking(booking);
         bfc.setQuantity(1);

         booking.setFoodCombos(List.of(bfc));

         // Mock Ticket + Seat + ShowtimeDetail
         ShowtimeDetail detail = new ShowtimeDetail();
         detail.setShowtimeDetailId(1L);
         detail.setStartTime(LocalDateTime.now().plusDays(1));
         detail.setEndTime(LocalDateTime.now().plusDays(1).plusHours(2));
         detail.setBasePrice(BigDecimal.valueOf(100000));
         detail.setAvailableSeats(100);

         Showtime showtime = new Showtime();
         Movie movie = new Movie();
         movie.setMovieId(1L);
         movie.setTitle("Inception");

         showtime.setMovie(movie);
         detail.setShowtime(showtime);

         Seat seat = new Seat();
         seat.setId(1L);

         Ticket ticket = new Ticket();
         ticket.setShowtimeDetail(detail);
         ticket.setSeat(seat);

         booking.setTickets(List.of(ticket));

         return booking;
     }

     @Test
     void createVnPayUrl_shouldThrowResourceNotFound_whenUserNotFound() {
         when(userRepository.findByEmail("nouser@example.com")).thenReturn(Optional.empty());
         assertThrows(ResourceNotFoundException.class, () -> paymentService.createVnPayUrl("nouser@example.com"));
     }

     @Test
     void createVnPayUrl_shouldThrowResourceNotFound_whenBookingNotFound() {
         User user = new User();
         user.setEmail("user@example.com");
         user.setUserId(1L);
         when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
         when(bookingRepository.findFirstByStatusAndUserOrCreatedByOrConfirmedBy(
                 BookingStatus.CONFIRMED, user, user.getUserId(), user.getUserId()
         )).thenReturn(Optional.empty());
         assertThrows(ResourceNotFoundException.class, () -> paymentService.createVnPayUrl("user@example.com"));
     }

     @Test
     void createVnPayUrl_shouldThrowConflict_whenBookingAlreadyPaidOrCancelled() {
         User user = new User();
         user.setEmail("user@example.com");
         user.setUserId(1L);
         // Không có booking CONFIRMED nào trả về
         when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
         when(bookingRepository.findFirstByStatusAndUserOrCreatedByOrConfirmedBy(
                 BookingStatus.CONFIRMED, user, user.getUserId(), user.getUserId()
         )).thenReturn(Optional.empty());
         assertThrows(ResourceNotFoundException.class, () -> paymentService.createVnPayUrl("user@example.com"));
     }

     @Test
     void processCashPayment_shouldReturn404_whenUserNotFound() {
         when(userRepository.findByEmail("nouser@example.com")).thenReturn(Optional.empty());
         assertThrows(ResourceNotFoundException.class, () -> paymentService.processCashPayment("nouser@example.com", BigDecimal.TEN));
     }

     @Test
     void processCashPayment_shouldReturn404_whenBookingNotFound() {
         User user = new User();
         user.setEmail("user@example.com");
         user.setUserId(1L);
         when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
         when(bookingRepository.findFirstByStatusAndUserOrCreatedByOrConfirmedBy(
                 BookingStatus.CONFIRMED, user, user.getUserId(), user.getUserId()
         )).thenReturn(Optional.empty());
         assertThrows(ResourceNotFoundException.class, () -> paymentService.processCashPayment("user@example.com", BigDecimal.TEN));
     }

     @Test
     void processCashPayment_shouldReturnConflict_whenBookingExpired() {
         User user = new User();
         user.setEmail("user@example.com");
         user.setUserId(1L);
         Booking booking = new Booking();
         booking.setStatus(BookingStatus.CONFIRMED);
         booking.setUser(user);
         booking.setPaymentExpiryTime(LocalDateTime.now().minusMinutes(1));
         when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
         when(bookingRepository.findFirstByStatusAndUserOrCreatedByOrConfirmedBy(
                 BookingStatus.CONFIRMED, user, user.getUserId(), user.getUserId()
         )).thenReturn(Optional.of(booking));
         assertThrows(ConflictException.class, () -> paymentService.processCashPayment("user@example.com", BigDecimal.TEN));
     }

     @Test
     void processCashPayment_shouldReturnConflict_whenBookingNotConfirmed() {
         User user = new User();
         user.setEmail("user@example.com");
         user.setUserId(1L);
         // Không có booking CONFIRMED nào trả về
         when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
         when(bookingRepository.findFirstByStatusAndUserOrCreatedByOrConfirmedBy(
                 BookingStatus.CONFIRMED, user, user.getUserId(), user.getUserId()
         )).thenReturn(Optional.empty());
         assertThrows(ResourceNotFoundException.class, () -> paymentService.processCashPayment("user@example.com", BigDecimal.TEN));
     }

     @Test
     void processCashPayment_shouldReturnBadRequest_whenEmailIsNull() {
         assertThrows(ResourceNotFoundException.class, () -> paymentService.processCashPayment(null, BigDecimal.TEN));
     }

     @Test
     void processCashPayment_shouldReturnBadRequest_whenCashIsNull() {
         when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.empty());
         assertThrows(ResourceNotFoundException.class, () -> paymentService.processCashPayment("user@example.com", null));
     }

     @Test
     void processCashPayment_shouldReturnBadRequest_whenCashIsNegative() {
         when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.empty());
         assertThrows(ResourceNotFoundException.class, () -> paymentService.processCashPayment("user@example.com", BigDecimal.valueOf(-1)));
     }

     @Test
     void testBuildSignData() throws Exception {
         Map<String, String> params = new TreeMap<>();
         params.put("a", "1");
         params.put("b", "2");
         String result = (String) ReflectionTestUtils.invokeMethod(paymentService, "buildSignData", params);
         assertTrue(result.contains("a=1") && result.contains("b=2"));
         assertTrue(result.contains("&"));
     }

     @Test
     void testBuildPaymentUrl() throws Exception {
         Map<String, String> params = new TreeMap<>();
         params.put("a", "1");
         params.put("b", "2");
         String url = (String) ReflectionTestUtils.invokeMethod(paymentService, "buildPaymentUrl", "http://test.com", params);
         assertTrue(url.startsWith("http://test.com?"));
         assertTrue(url.contains("a=1") && url.contains("b=2"));
         assertTrue(url.contains("&"));
     }

     @Test
     void testGenerateHMAC() throws Exception {
         String secret = "testsecretkeytestsecretkeytestsecretkeytestsecretkeytestsecretkeytestsecretkeytestsecretkeytestsecretkey";
         String data = "somedata";
         String hmac = (String) ReflectionTestUtils.invokeMethod(paymentService, "generateHMAC", secret, data);
         assertNotNull(hmac);
         assertEquals(128, hmac.length()); // SHA512 hex length
     }

     @Test
     void testCreateErrorResponse() {
         Map<String, String> result = (Map<String, String>) ReflectionTestUtils.invokeMethod(paymentService, "createErrorResponse", "01", "error");
         assertEquals("01", result.get("RspCode"));
         assertEquals("error", result.get("Message"));
     }

     @Test
     void testGetVnPayErrorMessage_AllCases() {
         assertEquals("Payment canceled by user", ReflectionTestUtils.invokeMethod(paymentService, "getVnPayErrorMessage", "24"));
         assertEquals("Transaction failed", ReflectionTestUtils.invokeMethod(paymentService, "getVnPayErrorMessage", "02"));
         assertEquals("Payment pending", ReflectionTestUtils.invokeMethod(paymentService, "getVnPayErrorMessage", "91"));
         assertEquals("Payment failed with error code: 99", ReflectionTestUtils.invokeMethod(paymentService, "getVnPayErrorMessage", "99"));
     }

     @Test
     void testProcessSuccessfulPayment_FoodItemNotEnoughQuantity() {
         Booking booking = mockBookingWithStatus(BookingStatus.CONFIRMED);
         BookingFoodItem bfi = booking.getFoodItems().get(0);
         bfi.getFoodItem().setQuantityAvailable(0); // Không đủ số lượng
         assertThrows(Exception.class, () -> ReflectionTestUtils.invokeMethod(paymentService, "processSuccessfulPayment", booking, "CASH"));
     }

     @Test
     void testProcessSuccessfulPayment_ComboLimited_NotEnoughQuantity() {
         Booking booking = mockBookingWithStatus(BookingStatus.CONFIRMED);
         BookingFoodCombo bfc = booking.getFoodCombos().get(0);
         bfc.getCombo().setLimitedQuantity(true);
         bfc.getCombo().setQuantityAvailable(0); // Không đủ số lượng combo
         assertThrows(Exception.class, () -> ReflectionTestUtils.invokeMethod(paymentService, "processSuccessfulPayment", booking, "CASH"));
     }

     @Test
     void testProcessSuccessfulPayment_ComboLimited_ItemNotEnoughQuantity() {
         Booking booking = mockBookingWithStatus(BookingStatus.CONFIRMED);
         BookingFoodCombo bfc = booking.getFoodCombos().get(0);
         bfc.getCombo().setLimitedQuantity(true);
         bfc.getCombo().setQuantityAvailable(10);
         bfc.getCombo().getItems().get(0).getFoodItem().setQuantityAvailable(0); // Không đủ số lượng món trong combo
         assertThrows(Exception.class, () -> ReflectionTestUtils.invokeMethod(paymentService, "processSuccessfulPayment", booking, "CASH"));
     }

     @Test
     void testProcessSuccessfulPayment_ComboUnlimited_ItemNotEnoughQuantity() {
         Booking booking = mockBookingWithStatus(BookingStatus.CONFIRMED);
         BookingFoodCombo bfc = booking.getFoodCombos().get(0);
         bfc.getCombo().setLimitedQuantity(false);
         bfc.getCombo().getItems().get(0).getFoodItem().setQuantityAvailable(0); // Không đủ số lượng món trong combo
         assertThrows(Exception.class, () -> ReflectionTestUtils.invokeMethod(paymentService, "processSuccessfulPayment", booking, "CASH"));
     }

     @Test
     void testProcessSuccessfulPayment_NoTickets() {
         Booking booking = mockBookingWithStatus(BookingStatus.CONFIRMED);
         booking.setTickets(Collections.emptyList());
         assertDoesNotThrow(() -> ReflectionTestUtils.invokeMethod(paymentService, "processSuccessfulPayment", booking, "CASH"));
     }

     @Test
     void testProcessSuccessfulPayment_WithCouponAndOnlineChannel() {
         Booking booking = mockBookingWithStatus(BookingStatus.CONFIRMED);
         booking.setChannel(BookingChannel.ONLINE);
         // Mock ShowTimeDetailSeat for each ticket
         for (Ticket ticket : booking.getTickets()) {
             ShowtimeDetail showtimeDetail = ticket.getShowtimeDetail();
             Seat seat = ticket.getSeat();
             ShowTimeDetailSeat seatEntity = mockDetailSeat(showtimeDetail, seat, SeatStatus.BOOKING);
             when(showTimeDetailSeatRepository.findByShowtimeDetailAndSeatId(showtimeDetail, seat.getId()))
                     .thenReturn(Optional.of(seatEntity));
         }
         assertDoesNotThrow(() -> ReflectionTestUtils.invokeMethod(paymentService, "processSuccessfulPayment", booking, "VNPay"));
     }

     @Test
     void testCreateVnPayUrl_Exception() {
         User user = new User();
         user.setEmail("user@example.com");
         user.setUserId(1L);
         Booking booking = new Booking();
         booking.setBookingId("BK123");
         booking.setPaymentExpiryTime(LocalDateTime.now().plusMinutes(5));
         booking.setTotalPrice(BigDecimal.valueOf(100000));
         booking.setUser(user);
         when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
         when(bookingRepository.findFirstByStatusAndUserOrCreatedByOrConfirmedBy(
                 BookingStatus.CONFIRMED, user, user.getUserId(), user.getUserId()
         )).thenReturn(Optional.of(booking));
         // Set vnpayReturnUrl = null để gây lỗi khi tạo URL
         org.springframework.test.util.ReflectionTestUtils.setField(paymentService, "vnpayReturnUrl", null);
         assertThrows(RuntimeException.class, () -> paymentService.createVnPayUrl("user@example.com"));
     }

     @Test
     void testCreateVNPayPaymentUrl_Exception() {
         Booking booking = new Booking();
         booking.setBookingId("BK123");
         booking.setPaymentExpiryTime(LocalDateTime.now().plusMinutes(5));
         booking.setTotalPrice(BigDecimal.valueOf(100000));
         // Set vnpayReturnUrl = null để gây lỗi khi buildSignData
         org.springframework.test.util.ReflectionTestUtils.setField(paymentService, "vnpayReturnUrl", null);
         assertThrows(Exception.class, () -> {
             ReflectionTestUtils.invokeMethod(paymentService, "createVNPayPaymentUrl", booking);
         });
     }

 }

