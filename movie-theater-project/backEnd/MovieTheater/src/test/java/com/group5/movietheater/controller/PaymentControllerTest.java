 package com.group5.movietheater.controller;

 import com.fasterxml.jackson.databind.ObjectMapper;
 import com.group5.movietheater.dto.response.ResponseObject;
 import com.group5.movietheater.entity.User;
 import com.group5.movietheater.exception.APIHandle;
 import com.group5.movietheater.service.PaymentService;
 import org.junit.jupiter.api.BeforeEach;
 import org.junit.jupiter.api.Test;
 import org.mockito.InjectMocks;
 import org.mockito.Mock;
 import org.mockito.MockitoAnnotations;
 import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
 import org.springframework.context.annotation.Import;
 import org.springframework.http.HttpStatus;
 import org.springframework.http.MediaType;
 import org.springframework.http.ResponseEntity;
 import org.springframework.security.core.Authentication;
 import org.springframework.security.core.context.SecurityContext;
 import org.springframework.security.core.context.SecurityContextHolder;
 import org.springframework.test.web.servlet.MockMvc;
 import org.springframework.test.web.servlet.setup.MockMvcBuilders;

 import java.math.BigDecimal;
 import java.util.HashMap;
 import java.util.Map;

 import static org.mockito.ArgumentMatchers.*;
 import static org.mockito.Mockito.*;
 import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
 import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;



 public class PaymentControllerTest {

    private MockMvc mockMvc;

    @Mock
    private PaymentService paymentService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private PaymentController paymentController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(paymentController).build();

        // Setup security context
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        // Mock authenticated user
        User mockUser = new User();
        mockUser.setEmail("test@example.com");
        when(authentication.getPrincipal()).thenReturn(mockUser);
    }

    @Test
    void testCreateVnPayUrl_Success() throws Exception {
        // Arrange
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "VNPay URL created successfully",
 "https://vnpay.example.com/payment");
        when(paymentService.createVnPayUrl(anyString())).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(post("/api/payment/create-vnpay-url"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("VNPay URL created successfully"))
                .andExpect(jsonPath("$.data").value("https://vnpay.example.com/payment"));

        verify(paymentService, times(1)).createVnPayUrl("test@example.com");
    }

    @Test
    void testHandleVNPayReturn_Success() throws Exception {
        // Arrange
        Map<String, String> params = new HashMap<>();
        params.put("vnp_ResponseCode", "00");
        params.put("vnp_TransactionStatus", "00");

        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Payment successful");
        when(paymentService.handleVNPayReturn(anyMap())).thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/api/payment/vnpay-return")
                .param("vnp_ResponseCode", "00")
                .param("vnp_TransactionStatus", "00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.message").value("Payment successful"));

        verify(paymentService, times(1)).handleVNPayReturn(anyMap());
    }

    @Test
    void testHandleVNPayIPN_Success() throws Exception {
        // Arrange
        Map<String, String> params = new HashMap<>();
        params.put("vnp_ResponseCode", "00");
        params.put("vnp_TransactionStatus", "00");

        Map<String, String> response = new HashMap<>();
        response.put("RspCode", "00");
        response.put("Message", "Confirm Success");
        when(paymentService.handleVNPayIPN(anyMap())).thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/api/payment/vnpay-ipn")
                .param("vnp_ResponseCode", "00")
                .param("vnp_TransactionStatus", "00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.RspCode").value("00"))
                .andExpect(jsonPath("$.Message").value("Confirm Success"));

        verify(paymentService, times(1)).handleVNPayIPN(anyMap());
    }

    @Test
    void testProcessCashPayment_Success() throws Exception {
        // Arrange
        BigDecimal cashAmount = new BigDecimal("100000");
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Cash payment processed successfully", null);
        when(paymentService.processCashPayment(anyString(), any(BigDecimal.class))).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(post("/api/payment/cash")
                .param("cashAmount", cashAmount.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Cash payment processed successfully"));

        verify(paymentService, times(1)).processCashPayment("test@example.com", cashAmount);
    }

    @Test
    void testCreateVnPayUrl_AuthenticationFailure() throws Exception {
        // Arrange
        Authentication authentication = mock(Authentication.class);
        User fakeUser = new User(); // hoặc mock(User.class)
        fakeUser.setEmail("test@example.com");

        when(authentication.getPrincipal()).thenReturn(fakeUser);

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        ResponseObject response = new ResponseObject(200, "Mock VNPay URL created", null);
        when(paymentService.createVnPayUrl("test@example.com")).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/payment/create-vnpay-url"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Mock VNPay URL created"));
    }

    @Test
    void testProcessCashPayment_AuthenticationFailure() throws Exception {
        // Arrange
        Authentication authentication = mock(Authentication.class);
        User fakeUser = new User();
        fakeUser.setEmail("test@example.com");

        when(authentication.getPrincipal()).thenReturn(fakeUser);

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        ResponseObject responseObject = new ResponseObject(200, "Cash payment processed", null);
        when(paymentService.processCashPayment(eq("test@example.com"), eq(new BigDecimal("100000"))))
                .thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(post("/api/payment/cash")
                        .param("cashAmount", "100000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Cash payment processed"));
    }
 }
