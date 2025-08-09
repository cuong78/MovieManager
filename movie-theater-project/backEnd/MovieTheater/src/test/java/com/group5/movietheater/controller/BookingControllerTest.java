 package com.group5.movietheater.controller;

 import com.fasterxml.jackson.databind.ObjectMapper;
 import com.group5.movietheater.dto.request.BookingRequest;
 import com.group5.movietheater.dto.request.FoodItemOrder;
 import com.group5.movietheater.dto.request.FoodOnlyBookingRequest;
 import com.group5.movietheater.dto.response.ResponseObject;
 import com.group5.movietheater.entity.*;
 import com.group5.movietheater.enums.BookingStatus;
 import com.group5.movietheater.exception.APIHandle;
 import com.group5.movietheater.repository.UserRepository;
 import com.group5.movietheater.service.BookingService;
 import org.junit.jupiter.api.BeforeEach;
 import org.junit.jupiter.api.Test;
 import org.mockito.InjectMocks;
 import org.mockito.Mock;
 import org.mockito.MockitoAnnotations;
 import org.springframework.context.annotation.Import;
 import org.springframework.http.HttpStatus;
 import org.springframework.http.MediaType;
 import org.springframework.http.ResponseEntity;
 import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
 import org.springframework.security.core.Authentication;
 import org.springframework.security.core.context.SecurityContext;
 import org.springframework.security.core.context.SecurityContextHolder;
 import org.springframework.security.test.context.support.WithMockUser;
 import org.springframework.test.web.servlet.MockMvc;
 import org.springframework.test.web.servlet.setup.MockMvcBuilders;

 import java.time.LocalDateTime;
 import java.util.*;

 import static org.mockito.ArgumentMatchers.*;
 import static org.mockito.Mockito.*;
 import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
 import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
 @Import(APIHandle.class)
 public class BookingControllerTest {

    private MockMvc mockMvc;

    @Mock
    private BookingService bookingService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BookingController bookingController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(bookingController).build();

        // Setup security context
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        // Mock authenticated user
        User mockUser = new User();
        mockUser.setEmail("test@example.com");
        mockUser.setUsername("testuser");
        when(authentication.getPrincipal()).thenReturn(mockUser);
    }

    @Test
    void testCreateBooking_Success() throws Exception {
        // Arrange
        BookingRequest request = new BookingRequest();
        // Set necessary fields in request

        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Booking created successfully",
 null);
        when(bookingService.createBooking(anyString(), any(BookingRequest.class))).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(post("/api/booking")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Booking created successfully"));

        verify(bookingService, times(1)).createBooking(eq("test@example.com"), any(BookingRequest.class));
    }

    @Test
    void testCreateFoodOnlyBooking_Success() throws Exception {
        // Arrange request
        FoodOnlyBookingRequest request = new FoodOnlyBookingRequest();
        request.setFoodItems(List.of(new FoodItemOrder(1L, 2)));

        // Create a response with fixed data (avoid LocalDateTime.now() which can cause serialization issues in tests)
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("bookingId", "BK123");
        responseData.put("confirmExpiryTime", "2023-12-31T23:59:59");

        ResponseObject responseObject = new ResponseObject(
                HttpStatus.CREATED.value(),
                "Food-only booking created",
                responseData
        );

        // Make sure we're mocking with the correct parameters
        when(bookingService.createFoodOnlyBooking(
                eq("test@example.com"), any(FoodOnlyBookingRequest.class), isNull())
        ).thenReturn(responseObject);

        // Configure mockMvc to print response for debugging
        mockMvc.perform(post("/api/booking/food-only")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.CREATED.value()))
                .andExpect(jsonPath("$.message").value("Food-only booking created"))
                .andExpect(jsonPath("$.data.bookingId").value("BK123"));

        verify(bookingService, times(1)).createFoodOnlyBooking(
                eq("test@example.com"), any(FoodOnlyBookingRequest.class), isNull());
    }



    @Test
    void testGetMyBookings_Success() throws Exception {
        // Arrange
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Bookings retrieved successfully",
 new ArrayList<>());
        when(bookingService.getMyBookingsByUsername(anyString())).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/booking/my-bookings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Bookings retrieved successfully"));

        verify(bookingService, times(1)).getMyBookingsByUsername(eq("testuser"));
    }

    @Test
    void testCreateBooking_WithDetailedResponse() throws Exception {
        // Arrange
        BookingRequest request = new BookingRequest();
        // setup request with necessary fields

        Map<String, Object> responseData = new HashMap<>();
        responseData.put("bookingId", "BK123");
        responseData.put("totalAmount", 150.0);

        ResponseObject response = new ResponseObject(200, "Booking created successfully", responseData);
        when(bookingService.createBooking(eq("test@example.com"), any(BookingRequest.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/booking")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.message").value("Booking created successfully"))
                .andExpect(jsonPath("$.data.bookingId").value("BK123"))
                .andExpect(jsonPath("$.data.totalAmount").value(150.0));

        verify(bookingService, times(1)).createBooking(eq("test@example.com"), any(BookingRequest.class));
    }

    @Test
    void testCreateFoodOnlyBooking_WithBookingId() throws Exception {
        FoodOnlyBookingRequest request = new FoodOnlyBookingRequest();
        request.setFoodItems(List.of(new FoodItemOrder(1L, 2)));
        String bookingId = "BK001";

        // Mock service
        ResponseObject response = new ResponseObject(
                HttpStatus.CREATED.value(), "Success", Map.of("bookingId", bookingId)
        );
        when(bookingService.createFoodOnlyBooking(eq("test@example.com"), any(), eq(bookingId)))
                .thenReturn(response);

        // Act & Assert - Note: Controller returns HTTP 200 (OK) even though the ResponseObject has status 201
        mockMvc.perform(post("/api/booking/food-only")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .param("bookingId", bookingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.CREATED.value()))
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data.bookingId").value(bookingId));

        verify(bookingService, times(1)).createFoodOnlyBooking(
                eq("test@example.com"), any(FoodOnlyBookingRequest.class), eq(bookingId));
    }

     @Test
     void testGenerateQRCode_Failure() throws Exception {
         String bookingId = "BK001";
         when(bookingService.generateQRCodeImage(bookingId)).thenThrow(new RuntimeException("QR error"));

         mockMvc.perform(get("/api/booking/generate-qr/{bookingId}", bookingId))
                 .andExpect(status().isInternalServerError());
     }


     @Test
     void testScanQRCode_Success() throws Exception {
         String bookingId = "BK001";
         ResponseObject response = new ResponseObject(200, "Scanned", null);
         when(bookingService.processQRScan(eq(bookingId), any(User.class))).thenReturn(response);

         mockMvc.perform(post("/api/booking/scan-qr").param("bookingId", bookingId))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.message").value("Scanned"));
     }

     @Test
     void testGetLatestPaidBookingQRImage_NotFound() throws Exception {
         ResponseObject response = new ResponseObject(404, "Not found", null);
         when(bookingService.getLatestPaidBooking(anyString())).thenReturn(response);

         mockMvc.perform(get("/api/booking/latest-paid-qr"))
                 .andExpect(status().isNotFound());
     }

     @Test
     void testGetLatestPaidBookingQRImage_BadRequestDueToUnpaidBooking() throws Exception {
         Map<String, Object> data = new HashMap<>();
         data.put("bookingId", "BK001");
         ResponseObject response = new ResponseObject(200, "OK", data);
         Booking unpaidBooking = new Booking();
         unpaidBooking.setStatus(BookingStatus.CANCELLED);

         when(bookingService.getLatestPaidBooking(anyString())).thenReturn(response);
         when(bookingService.getBookingById("BK001")).thenReturn(unpaidBooking);

         mockMvc.perform(get("/api/booking/latest-paid-qr"))
                 .andExpect(status().isBadRequest());
     }

     @Test
     void testGetLatestPaidBookingQRImage_Exception() throws Exception {
         when(bookingService.getLatestPaidBooking(anyString())).thenThrow(new RuntimeException("error"));

         mockMvc.perform(get("/api/booking/latest-paid-qr"))
                 .andExpect(status().isInternalServerError());
     }

     @Test
     void testPreviewBooking() throws Exception {
         ResponseObject response = new ResponseObject(200, "Preview", null);
         when(bookingService.getPendingBooking(any(User.class))).thenReturn(response);

         mockMvc.perform(get("/api/booking/preview"))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.message").value("Preview"));
     }

     @Test
     void testCancelPendingBooking() throws Exception {
         ResponseObject response = new ResponseObject(200, "Canceled", null);
         when(bookingService.cancelPendingBooking(anyString())).thenReturn(response);

         mockMvc.perform(delete("/api/booking/cancel"))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.message").value("Canceled"));
     }

     @Test
     void testConfirmBooking() throws Exception {
         ResponseObject response = new ResponseObject(200, "Confirmed", null);
         when(bookingService.confirmBooking(anyString(), any(), any(), any(), any())).thenReturn(response);

         mockMvc.perform(post("/api/booking/confirm")
                         .param("phone", "123")
                         .param("promotionId", "1")
                         .param("couponCode", "ABC")
                         .param("pointsToUse", "10"))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.message").value("Confirmed"));
     }

     @Test
     void testGetLatestPaidBooking() throws Exception {
         ResponseObject response = new ResponseObject(200, "Latest paid", null);
         when(bookingService.getLatestPaidBooking(anyString())).thenReturn(response);

         mockMvc.perform(get("/api/booking/latest-paid"))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.message").value("Latest paid"));
     }

     @Test
     void testCleanupExpiredBookings_Success() throws Exception {
         mockMvc.perform(post("/api/booking/cleanup-expired"))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.message").value("Expired bookings cleanup completed successfully"));
         verify(bookingService).ExpiredBookings();
     }

     @Test
     void testGetBookingPublic_Success() throws Exception {
         Booking booking = new Booking();
         booking.setBookingId("BK001");
         booking.setStatus(BookingStatus.PAID);
         booking.setBookingDate(LocalDateTime.now());
         Ticket ticket = mock(Ticket.class);
         Seat seat = mock(Seat.class);
         ShowtimeDetail showtimeDetail = mock(ShowtimeDetail.class);
         Showtime showtime = mock(Showtime.class);
         CinemaRoom room = mock(CinemaRoom.class);

         when(seat.getSeatNumber()).thenReturn("A1");
         when(room.getRoomName()).thenReturn("Room1");
         when(showtime.getCinemaRoom()).thenReturn(room);
         when(showtimeDetail.getShowtime()).thenReturn(showtime);
         when(showtimeDetail.getStartTime()).thenReturn(LocalDateTime.now());

         when(ticket.getSeat()).thenReturn(seat);
         when(ticket.getShowtimeDetail()).thenReturn(showtimeDetail);

         booking.setTickets(List.of(ticket));

         when(bookingService.getBookingById("BK001")).thenReturn(booking);

         mockMvc.perform(get("/api/booking/public/BK001"))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.data.bookingId").value("BK001"));
     }

     @Test
     void testGetBookingPublic_NotFound() throws Exception {
         when(bookingService.getBookingById("BK404")).thenReturn(null);

         mockMvc.perform(get("/api/booking/public/BK404"))
                 .andExpect(status().isNotFound())
                 .andExpect(jsonPath("$.message").value("Booking not found"));
     }

     @Test
     void testGetBookingPublic_Exception() throws Exception {
         when(bookingService.getBookingById("BK500")).thenThrow(new RuntimeException("Error"));

         mockMvc.perform(get("/api/booking/public/BK500"))
                 .andExpect(status().isInternalServerError())
                 .andExpect(jsonPath("$.message").value("Error"));
     }

     @Test
     void testGetPriceBooking_Success() throws Exception {
         ResponseObject response = new ResponseObject(200, "Price calculated", null);
         when(bookingService.GetPriceBeforeConfirm(anyString(), any(), any(), any(), any())).thenReturn(response);

         mockMvc.perform(post("/api/booking/getPriceBooking")
                         .param("phone", "123456789")
                         .param("promotionId", "1")
                         .param("couponCode", "ABC")
                         .param("pointsToUse", "100"))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.message").value("Price calculated"));
     }

     @Test
     void testGenerateQRCode_Success() throws Exception {
         String bookingId = "BK123";
         byte[] mockQR = new byte[]{1, 2, 3};
         when(bookingService.generateQRCodeImage(bookingId)).thenReturn(mockQR);

         mockMvc.perform(get("/api/booking/generate-qr/{bookingId}", bookingId))
                 .andExpect(status().isOk())
                 .andExpect(content().contentType(MediaType.IMAGE_PNG))
                 .andExpect(content().bytes(mockQR));
     }

     @Test
     void testCleanupExpiredBookings_Exception() throws Exception {
         doThrow(new RuntimeException("Cleanup error")).when(bookingService).ExpiredBookings();

         mockMvc.perform(post("/api/booking/cleanup-expired"))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(500))
                 .andExpect(jsonPath("$.message").value("Error occurred during cleanup: Cleanup error"));
     }

     @Test
     void testGetLatestPaidBooking_Error() throws Exception {
         ResponseObject response = new ResponseObject(500, "Server error", null);
         when(bookingService.getLatestPaidBooking(anyString())).thenReturn(response);

         mockMvc.perform(get("/api/booking/latest-paid"))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(500));
     }


     @Test
     void testGetLatestPaidBookingQRImage_Success() throws Exception {
         User currentUser = new User();
         currentUser.setEmail("user@example.com");

         String bookingId = "abc123";
         Booking mockBooking = new Booking();
         mockBooking.setBookingId(bookingId);
         mockBooking.setStatus(BookingStatus.PAID);

         Map<String, Object> data = new HashMap<>();
         data.put("bookingId", bookingId);
         ResponseObject bookingResponse = new ResponseObject(200, "OK", data);

         byte[] fakeQrCode = "qr".getBytes();

         when(authentication.getPrincipal()).thenReturn(currentUser);
         when(bookingService.getLatestPaidBooking(eq(currentUser.getEmail()))).thenReturn(bookingResponse);
         when(bookingService.getBookingById(eq(bookingId))).thenReturn(mockBooking);
         when(bookingService.generateQRCodeImage(eq(bookingId))).thenReturn(fakeQrCode);

         mockMvc.perform(get("/api/booking/latest-paid-qr"))
                 .andExpect(status().isOk())
                 .andExpect(content().contentType(MediaType.IMAGE_PNG))
                 .andExpect(content().bytes(fakeQrCode));
     }

     @Test
     void testGetLatestPaidBookingQRImage_BookingNotFound() throws Exception {
         User currentUser = new User();
         currentUser.setEmail("user@example.com");

         ResponseObject bookingResponse = new ResponseObject(404, "Not found", null);

         when(authentication.getPrincipal()).thenReturn(currentUser);
         when(bookingService.getLatestPaidBooking(eq(currentUser.getEmail()))).thenReturn(bookingResponse);

         mockMvc.perform(get("/api/booking/latest-paid-qr"))
                 .andExpect(status().isNotFound());
     }

     @Test
     void testGetLatestPaidBookingQRImage_BookingStatusNotPaid() throws Exception {
         User currentUser = new User();
         currentUser.setEmail("user@example.com");

         String bookingId = "abc123";
         Booking mockBooking = new Booking();
         mockBooking.setBookingId(bookingId);
         mockBooking.setStatus(BookingStatus.PENDING);

         Map<String, Object> data = new HashMap<>();
         data.put("bookingId", bookingId);
         ResponseObject bookingResponse = new ResponseObject(200, "OK", data);

         when(authentication.getPrincipal()).thenReturn(currentUser);
         when(bookingService.getLatestPaidBooking(eq(currentUser.getEmail()))).thenReturn(bookingResponse);
         when(bookingService.getBookingById(eq(bookingId))).thenReturn(mockBooking);

         mockMvc.perform(get("/api/booking/latest-paid-qr"))
                 .andExpect(status().isBadRequest());
     }




 }
