 package com.group5.movietheater.controller;

 import com.fasterxml.jackson.databind.ObjectMapper;
 import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
 import com.group5.movietheater.dto.request.TransactionHistoryRequest;
 import com.group5.movietheater.dto.request.TransactionSearchRequest;
 import com.group5.movietheater.dto.response.ResponseObject;
 import com.group5.movietheater.entity.User;
 import com.group5.movietheater.service.TransactionService;
 import org.junit.jupiter.api.BeforeEach;
 import org.junit.jupiter.api.Test;
 import static org.junit.jupiter.api.Assertions.fail;
 import org.mockito.InjectMocks;
 import org.mockito.Mock;
 import org.mockito.MockitoAnnotations;
 import org.springframework.http.HttpStatus;
 import org.springframework.http.MediaType;
 import org.springframework.security.core.Authentication;
 import org.springframework.security.core.context.SecurityContext;
 import org.springframework.security.core.context.SecurityContextHolder;
 import org.springframework.test.web.servlet.MockMvc;
 import org.springframework.test.web.servlet.setup.MockMvcBuilders;

 import java.time.LocalDate;
 import java.util.ArrayList;
 import java.util.List;

 import static org.mockito.ArgumentMatchers.*;
 import static org.mockito.Mockito.*;
 import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
 import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

 public class TransactionControllerTest {

    private MockMvc mockMvc;

    @Mock
    private TransactionService transactionService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private TransactionController transactionController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(transactionController).build();
        objectMapper.registerModule(new JavaTimeModule()); // For handling LocalDate serialization

        // Setup security context
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        // Mock authenticated user
        User mockUser = new User();
        mockUser.setEmail("test@example.com");
        when(authentication.getPrincipal()).thenReturn(mockUser);
    }

    @Test
    void testGetAllTransactions_Success() throws Exception {
        // Arrange
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "All transactions retrieved successfully", new ArrayList<>());
        when(transactionService.getAllTransactions()).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/transactions/admin/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("All transactions retrieved successfully"));

        verify(transactionService, times(1)).getAllTransactions();
    }

    @Test
    void testGetTransactionsByMovie_Success() throws Exception {
        // Arrange
        Long movieId = 1L;
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Transactions by movie retrieved successfully", new ArrayList<>());
        when(transactionService.getTransactionsByMovie(anyLong())).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/transactions/admin/by-movie/{movieId}", movieId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Transactions by movie retrieved successfully"));

        verify(transactionService, times(1)).getTransactionsByMovie(movieId);
    }

    @Test
    void testGetTransactionsByRoomAndDate_Success() throws Exception {
        // Arrange
        Long roomId = 1L;
        LocalDate date = LocalDate.of(2023, 1, 1);
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Transactions by room and date retrieved successfully", new ArrayList<>());
        when(transactionService.getTransactionsByRoomAndDate(anyLong(),
 any(LocalDate.class))).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/transactions/admin/by-room-and-date")
                .param("roomId", roomId.toString())
                .param("date", date.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Transactions by room and date retrieved successfully"));

        verify(transactionService, times(1)).getTransactionsByRoomAndDate(roomId, date);
    }

    @Test
    void testGetMyTransactions_Success() throws Exception {
        // Arrange
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "My transactions retrieved successfully", new ArrayList<>());
        when(transactionService.getTransactionsByUser(anyString())).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/transactions/my-transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("My transactions retrieved successfully"));

        verify(transactionService, times(1)).getTransactionsByUser("test@example.com");
    }

    @Test
    void testGetMyTransactionsByMovie_Success() throws Exception {
        // Arrange
        Long movieId = 1L;
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "My transactions by movie retrieved successfully", new ArrayList<>());
        when(transactionService.getUserTransactionsByMovie(anyString(), anyLong())).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/transactions/my-transactions/movie/{movieId}", movieId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("My transactions by movie retrieved successfully"));

        verify(transactionService, times(1)).getUserTransactionsByMovie("test@example.com", movieId);
    }

    @Test
    void testSearchTransactions_Success() throws Exception {
        // Arrange
        TransactionSearchRequest searchRequest = new TransactionSearchRequest();
        // Set necessary fields in searchRequest

        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Transactions search results", new
 ArrayList<>());
        when(transactionService.searchTransactions(any(TransactionSearchRequest.class), anyInt(),
 anyInt())).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/transactions/transactions/search")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Transactions search results"));

        verify(transactionService, times(1)).searchTransactions(any(TransactionSearchRequest.class), eq(0), eq(10));
    }

    @Test
    void testGetMyTransactionHistory_Success() throws Exception {
        // Arrange
        TransactionHistoryRequest historyRequest = new TransactionHistoryRequest();
        // Set necessary fields in historyRequest

        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Transaction history retrieved successfully", new ArrayList<>());
        when(transactionService.getMyTransactionHistory(anyString(), any(TransactionHistoryRequest.class), anyInt(),
 anyInt())).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(post("/api/transactions/transactions/my-history")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(historyRequest))
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Transaction history retrieved successfully"));

        verify(transactionService, times(1)).getMyTransactionHistory(eq("test@example.com"),
 any(TransactionHistoryRequest.class), eq(0), eq(10));
    }

    @Test
    void testGetMyTransactions_AuthenticationFailure() throws Exception {
        // Arrange
        // Return a String instead of a User object to cause ClassCastException
        when(authentication.getPrincipal()).thenReturn("not_a_user_object");

        // Act & Assert
        try {
            mockMvc.perform(get("/api/transactions/my-transactions"))
                    .andExpect(status().isInternalServerError());
        } catch (Exception e) {
            // Expected exception due to ClassCastException
            verify(transactionService, never()).getTransactionsByUser(anyString());
            return;
        }

        // If we get here, the test should fail because we expected an exception
        fail("Expected exception was not thrown");
    }
 }
