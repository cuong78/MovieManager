package com.group5.movietheater.serviceimpl;


import com.group5.movietheater.dto.request.TransactionHistoryRequest;
import com.group5.movietheater.dto.request.TransactionSearchRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.dto.response.TransactionHistoryResponse;
import com.group5.movietheater.dto.response.TransactionResponse;
import com.group5.movietheater.dto.response.TransactionSearchResponse;
import com.group5.movietheater.entity.Booking;
import com.group5.movietheater.entity.Transaction;
import com.group5.movietheater.exception.exceptions.ResourceNotFoundException;
import com.group5.movietheater.mapper.TransactionMapper;
import com.group5.movietheater.repository.CinemaRoomRepository;
import com.group5.movietheater.repository.MovieRepository;
import com.group5.movietheater.repository.TransactionRepository;
import com.group5.movietheater.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class TransactionServiceImplTest {
   @Mock
   private TransactionRepository transactionRepository;

   @Mock
   private UserRepository userRepository;

   @Mock
   private MovieRepository movieRepository;

   @Mock
   private CinemaRoomRepository cinemaRoomRepository;

   private TransactionMapper transactionMapper = new TransactionMapper(); // real mapper

   private TransactionServiceImpl transactionService;

   @BeforeEach
   void setUp() {
       transactionMapper = new TransactionMapper();
       transactionService = new TransactionServiceImpl(
               transactionRepository,
               userRepository,
               movieRepository,
               cinemaRoomRepository,
               transactionMapper
       );
   }

   @Test
   void testGetAllTransactions_WithData_ShouldReturnMappedList() {
       // Arrange
       Booking mockBooking = new Booking();
       mockBooking.setBookingId("BK001");

       Transaction tx = new Transaction();
       tx.setTransactionId(1L);
       tx.setBooking(mockBooking);
       tx.setUserId(101L);
       tx.setMovieId(201L);
       tx.setMovieName("Avengers");
       tx.setTransactionDate(LocalDateTime.now());
       tx.setStatus("SUCCESS");
       tx.setType("VNPay");
       tx.setAmount(BigDecimal.valueOf(150000));

       Mockito.when(transactionRepository.findAllByOrderByTransactionDateDesc())
               .thenReturn(List.of(tx));

       // Act
       ResponseObject result = transactionService.getAllTransactions();

       // Assert
       assertEquals(200, result.getStatusCode());
       assertEquals("All transactions retrieved successfully", result.getMessage());

       List<?> data = (List<?>) result.getData();
       assertEquals(1, data.size());

       TransactionResponse response = (TransactionResponse) data.get(0);
       assertEquals("BK001", response.getBookingId());
       assertEquals("101", response.getUserId());
       assertEquals("Avengers", response.getMovieTitle());
       assertEquals("SUCCESS", response.getStatus());
       assertEquals("VNPay", response.getType());
       assertEquals(BigDecimal.valueOf(150000), response.getAmount());
   }

   @Test
   void testGetAllTransactions_EmptyList_ShouldReturnEmptyResponse() {
       Mockito.when(transactionRepository.findAllByOrderByTransactionDateDesc())
               .thenReturn(Collections.emptyList());

       ResponseObject result = transactionService.getAllTransactions();

       assertEquals(200, result.getStatusCode());
       assertEquals("All transactions retrieved successfully", result.getMessage());
       List<?> data = (List<?>) result.getData();
       assertNotNull(data);
       assertTrue(data.isEmpty());
   }

   @Test
   void testGetAllTransactions_NullBooking_ShouldMapWithoutBookingId() {
       Transaction tx = new Transaction();
       tx.setTransactionId(2L);
       tx.setBooking(null);
       tx.setUserId(102L);
       tx.setMovieId(null);
       tx.setMovieName(null);
       tx.setTransactionDate(LocalDateTime.now());
       tx.setStatus("FAILED");
       tx.setType("MOMO");
       tx.setAmount(BigDecimal.valueOf(50000));

       Mockito.when(transactionRepository.findAllByOrderByTransactionDateDesc())
               .thenReturn(List.of(tx));

       ResponseObject result = transactionService.getAllTransactions();

       assertEquals(200, result.getStatusCode());
       List<?> data = (List<?>) result.getData();
       assertEquals(1, data.size());

       TransactionResponse response = (TransactionResponse) data.get(0);
       assertNull(response.getBookingId()); // do booking null
       assertEquals("102", response.getUserId());
       assertEquals("FAILED", response.getStatus());
       assertEquals("MOMO", response.getType());
       assertEquals(BigDecimal.valueOf(50000), response.getAmount());
   }

   @Test
   void testGetTransactionsByMovie_WhenMovieExistsAndHasTransactions_ShouldReturnMappedList() {
       Long movieId = 1L;

       Mockito.when(movieRepository.existsById(movieId)).thenReturn(true);

       Transaction tx = new Transaction();
       tx.setTransactionId(1L);
       tx.setMovieId(movieId);
       tx.setMovieName("Batman");
       tx.setUserId(123L);
       tx.setTransactionDate(LocalDateTime.now());
       tx.setStatus("SUCCESS");
       tx.setType("MOMO");
       tx.setAmount(BigDecimal.valueOf(100000));

       Booking booking = new Booking();
       booking.setBookingId("BK01");
       tx.setBooking(booking);

       Mockito.when(transactionRepository.findByMovieIdOrderByTransactionDateDesc(movieId))
               .thenReturn(List.of(tx));

       ResponseObject result = transactionService.getTransactionsByMovie(movieId);

       assertEquals(200, result.getStatusCode());
       assertEquals("Transactions for movie retrieved successfully", result.getMessage());

       List<?> data = (List<?>) result.getData();
       assertEquals(1, data.size());

       TransactionResponse response = (TransactionResponse) data.get(0);
       assertEquals("BK01", response.getBookingId());
       assertEquals("123", response.getUserId());
       assertEquals("Batman", response.getMovieTitle());
   }

   @Test
   void testGetTransactionsByMovie_WhenMovieExistsButNoTransactions_ShouldReturnEmptyList() {
       Long movieId = 2L;

       Mockito.when(movieRepository.existsById(movieId)).thenReturn(true);
       Mockito.when(transactionRepository.findByMovieIdOrderByTransactionDateDesc(movieId))
               .thenReturn(Collections.emptyList());

       ResponseObject result = transactionService.getTransactionsByMovie(movieId);

       assertEquals(200, result.getStatusCode());
       assertEquals("Transactions for movie retrieved successfully", result.getMessage());

       List<?> data = (List<?>) result.getData();
       assertNotNull(data);
       assertTrue(data.isEmpty());
   }

   @Test
   void testGetTransactionsByMovie_WhenMovieDoesNotExist_ShouldThrowException() {
       Long movieId = 999L;
       Mockito.when(movieRepository.existsById(movieId)).thenReturn(false);

       ResourceNotFoundException exception = assertThrows(
               ResourceNotFoundException.class,
               () -> transactionService.getTransactionsByMovie(movieId)
       );

       assertEquals("Movie not found with id: " + movieId, exception.getMessage());
   }

   @Test
   void testGetTransactionsByRoomAndDate_WhenRoomExistsAndHasTransactions_ShouldReturnMappedList() {
       Long roomId = 1L;
       LocalDate date = LocalDate.of(2024, 6, 30);
       LocalDateTime startOfDay = date.atStartOfDay();
       LocalDateTime endOfDay = date.atTime(23, 59, 59);

       Mockito.when(cinemaRoomRepository.existsById(roomId)).thenReturn(true);

       Transaction tx = new Transaction();
       tx.setTransactionId(1L);
       tx.setTransactionDate(LocalDateTime.of(2024, 6, 30, 14, 30));
       tx.setUserId(100L);
       tx.setType("VNPay");
       tx.setStatus("SUCCESS");
       tx.setMovieId(5L);
       tx.setMovieName("Spider-Man");
       tx.setAmount(BigDecimal.valueOf(90000));
       Booking booking = new Booking();
       booking.setBookingId("BK123");
       tx.setBooking(booking);

       Mockito.when(transactionRepository

.findByBookingTicketsShowtimeDetailShowtimeCinemaRoomCinemaRoomIdAndTransactionDateBetweenOrderByTransactionDateDesc(
                               roomId, startOfDay, endOfDay))
               .thenReturn(List.of(tx));

       ResponseObject result = transactionService.getTransactionsByRoomAndDate(roomId, date);

       assertEquals(200, result.getStatusCode());
       assertEquals("Transactions for room and date retrieved successfully", result.getMessage());

       List<?> data = (List<?>) result.getData();
       assertEquals(1, data.size());

       TransactionResponse response = (TransactionResponse) data.get(0);
       assertEquals("BK123", response.getBookingId());
       assertEquals("100", response.getUserId());
       assertEquals("Spider-Man", response.getMovieTitle());
       assertEquals("VNPay", response.getType());
       assertEquals("SUCCESS", response.getStatus());
       assertEquals(BigDecimal.valueOf(90000), response.getAmount());
   }

   @Test
   void testGetTransactionsByRoomAndDate_WhenRoomExistsButNoTransactions_ShouldReturnEmptyList() {
       Long roomId = 2L;
       LocalDate date = LocalDate.of(2024, 6, 30);
       LocalDateTime start = date.atStartOfDay();
       LocalDateTime end = date.atTime(23, 59, 59);

       Mockito.when(cinemaRoomRepository.existsById(roomId)).thenReturn(true);
       Mockito.when(transactionRepository

.findByBookingTicketsShowtimeDetailShowtimeCinemaRoomCinemaRoomIdAndTransactionDateBetweenOrderByTransactionDateDesc(
                               roomId, start, end))
               .thenReturn(Collections.emptyList());

       ResponseObject result = transactionService.getTransactionsByRoomAndDate(roomId, date);

       assertEquals(200, result.getStatusCode());
       assertEquals("Transactions for room and date retrieved successfully", result.getMessage());

       List<?> data = (List<?>) result.getData();
       assertNotNull(data);
       assertTrue(data.isEmpty());
   }

   @Test
   void testGetTransactionsByRoomAndDate_WhenRoomDoesNotExist_ShouldThrowException() {
       Long roomId = 999L;
       LocalDate date = LocalDate.of(2024, 6, 30);

       Mockito.when(cinemaRoomRepository.existsById(roomId)).thenReturn(false);

       ResourceNotFoundException ex = assertThrows(
               ResourceNotFoundException.class,
               () -> transactionService.getTransactionsByRoomAndDate(roomId, date)
       );

       assertEquals("Cinema room not found with id: " + roomId, ex.getMessage());
   }

   @Test
   void testGetTransactionsByUser_WhenEmailNotExists_ShouldThrowException() {
       String email = "notfound@example.com";
       Mockito.when(userRepository.existsByEmail(email)).thenReturn(false);

       ResourceNotFoundException ex = assertThrows(
               ResourceNotFoundException.class,
               () -> transactionService.getTransactionsByUser(email)
       );

       assertEquals("User not found with email: " + email, ex.getMessage());
   }

   @Test
   void testGetTransactionsByUser_WhenUserIdIsNull_ShouldThrowException() {
       String email = "test@example.com";
       Mockito.when(userRepository.existsByEmail(email)).thenReturn(true);
       Mockito.when(userRepository.findUserIdByEmail(email)).thenReturn(null);

       ResourceNotFoundException ex = assertThrows(
               ResourceNotFoundException.class,
               () -> transactionService.getTransactionsByUser(email)
       );

       assertEquals("User not found with email: " + email, ex.getMessage());
   }

   @Test
   void testGetTransactionsByUser_WhenHasTransactions_ShouldReturnMappedList() {
       String email = "user@example.com";
       Long userId = 100L;

       Mockito.when(userRepository.existsByEmail(email)).thenReturn(true);
       Mockito.when(userRepository.findUserIdByEmail(email)).thenReturn(userId);

       Transaction tx = new Transaction();
       tx.setTransactionId(1L);
       tx.setUserId(userId);
       tx.setTransactionDate(LocalDateTime.now());
       tx.setStatus("SUCCESS");
       tx.setType("MOMO");
       tx.setMovieId(5L);
       tx.setMovieName("Inception");
       tx.setAmount(BigDecimal.valueOf(120000));
       Booking booking = new Booking();
       booking.setBookingId("BK789");
       tx.setBooking(booking);

       Mockito.when(transactionRepository.findByUserIdOrderByTransactionDateDesc(userId))
               .thenReturn(List.of(tx));

       ResponseObject result = transactionService.getTransactionsByUser(email);

       assertEquals(200, result.getStatusCode());
       assertEquals("User transactions retrieved successfully", result.getMessage());
       List<?> data = (List<?>) result.getData();
       assertEquals(1, data.size());

       TransactionResponse response = (TransactionResponse) data.get(0);
       assertEquals("BK789", response.getBookingId());
       assertEquals("Inception", response.getMovieTitle());
       assertEquals("SUCCESS", response.getStatus());
       assertEquals("MOMO", response.getType());
       assertEquals("100", response.getUserId());
   }

   @Test
   void testGetTransactionsByUser_WhenNoTransactions_ShouldReturnEmptyList() {
       String email = "user2@example.com";
       Long userId = 101L;

       Mockito.when(userRepository.existsByEmail(email)).thenReturn(true);
       Mockito.when(userRepository.findUserIdByEmail(email)).thenReturn(userId);
       Mockito.when(transactionRepository.findByUserIdOrderByTransactionDateDesc(userId))
               .thenReturn(Collections.emptyList());

       ResponseObject result = transactionService.getTransactionsByUser(email);

       assertEquals(200, result.getStatusCode());
       assertEquals("User transactions retrieved successfully", result.getMessage());
       List<?> data = (List<?>) result.getData();
       assertNotNull(data);
       assertTrue(data.isEmpty());
   }

   @Test
   void testUserNotFoundByEmail_ShouldThrowException() {
       String email = "notfound@example.com";
       Long movieId = 1L;

       Mockito.when(userRepository.existsByEmail(email)).thenReturn(false);

       ResourceNotFoundException ex = assertThrows(
               ResourceNotFoundException.class,
               () -> transactionService.getUserTransactionsByMovie(email, movieId)
       );

       assertEquals("User not found with email: " + email, ex.getMessage());
   }

   @Test
   void testMovieNotFoundById_ShouldThrowException() {
       String email = "user@example.com";
       Long movieId = 99L;

       Mockito.when(userRepository.existsByEmail(email)).thenReturn(true);
       Mockito.when(movieRepository.existsById(movieId)).thenReturn(false);

       ResourceNotFoundException ex = assertThrows(
               ResourceNotFoundException.class,
               () -> transactionService.getUserTransactionsByMovie(email, movieId)
       );

       assertEquals("Movie not found with id: " + movieId, ex.getMessage());
   }

   @Test
   void testUserIdNull_ShouldThrowException() {
       String email = "user@example.com";
       Long movieId = 10L;

       Mockito.when(userRepository.existsByEmail(email)).thenReturn(true);
       Mockito.when(movieRepository.existsById(movieId)).thenReturn(true);
       Mockito.when(userRepository.findUserIdByEmail(email)).thenReturn(null);

       ResourceNotFoundException ex = assertThrows(
               ResourceNotFoundException.class,
               () -> transactionService.getUserTransactionsByMovie(email, movieId)
       );

       assertEquals("User not found with email: " + email, ex.getMessage());
   }

   @Test
   void testValidUserAndMovieWithTransactions_ShouldReturnMappedList() {
       String email = "user@example.com";
       Long movieId = 10L;
       Long userId = 100L;

       Mockito.when(userRepository.existsByEmail(email)).thenReturn(true);
       Mockito.when(movieRepository.existsById(movieId)).thenReturn(true);
       Mockito.when(userRepository.findUserIdByEmail(email)).thenReturn(userId);

       Transaction tx = new Transaction();
       tx.setTransactionId(1L);
       tx.setUserId(userId);
       tx.setMovieId(movieId);
       tx.setMovieName("Interstellar");
       tx.setTransactionDate(LocalDateTime.now());
       tx.setStatus("SUCCESS");
       tx.setType("VNPay");
       tx.setAmount(BigDecimal.valueOf(120000));
       Booking booking = new Booking();
       booking.setBookingId("BK999");
       tx.setBooking(booking);

       Mockito.when(transactionRepository.findByUserIdAndMovieIdOrderByTransactionDateDesc(userId, movieId))
               .thenReturn(List.of(tx));

       ResponseObject result = transactionService.getUserTransactionsByMovie(email, movieId);

       assertEquals(200, result.getStatusCode());
       assertEquals("User transactions for movie retrieved successfully", result.getMessage());

       List<?> data = (List<?>) result.getData();
       assertEquals(1, data.size());

       TransactionResponse response = (TransactionResponse) data.get(0);
       assertEquals("BK999", response.getBookingId());
       assertEquals("100", response.getUserId());
       assertEquals("Interstellar", response.getMovieTitle());
   }

   @Test
   void testValidUserAndMovieWithNoTransactions_ShouldReturnEmptyList() {
       String email = "user2@example.com";
       Long movieId = 20L;
       Long userId = 101L;

       Mockito.when(userRepository.existsByEmail(email)).thenReturn(true);
       Mockito.when(movieRepository.existsById(movieId)).thenReturn(true);
       Mockito.when(userRepository.findUserIdByEmail(email)).thenReturn(userId);
       Mockito.when(transactionRepository.findByUserIdAndMovieIdOrderByTransactionDateDesc(userId, movieId))
               .thenReturn(Collections.emptyList());

       ResponseObject result = transactionService.getUserTransactionsByMovie(email, movieId);

       assertEquals(200, result.getStatusCode());
       assertEquals("User transactions for movie retrieved successfully", result.getMessage());
       List<?> data = (List<?>) result.getData();
       assertTrue(data.isEmpty());
   }


}
