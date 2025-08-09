package com.group5.movietheater.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.group5.movietheater.dto.request.LoyaltyReportRequest;
import com.group5.movietheater.dto.response.LoyaltyReportResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.LoyaltyReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;

import static com.fasterxml.jackson.databind.type.LogicalType.Map;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest
@ContextConfiguration(classes = LoyaltyReportControllerTest.TestConfig.class)
class LoyaltyReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LoyaltyReportService loyaltyReportService;

    @Autowired
    private ObjectMapper objectMapper;

    private LoyaltyReportRequest request;
    private LoyaltyReportResponse response;

    @BeforeEach
    void setup() {
        Map<String, Long> distribution = new HashMap<>();
        distribution.put("Gold", 30L);
        distribution.put("Silver", 20L);

        request = new LoyaltyReportRequest();
        response = LoyaltyReportResponse.builder()
                .programName("Test Program")
                .totalMembers(50)
                .totalPointsEarned(1000L)
                .totalPointsRedeemed(500L)
                .tierDistribution(distribution)
                .build();
    }

    @Test
    @WithMockUser(authorities = "REPORT_VIEW")
    void testGenerateLoyaltyReport_Success() throws Exception {
        ResponseObject successResponse = new ResponseObject(200, "Report generated successfully", response);
        Mockito.when(loyaltyReportService.generateReportResponse(eq(1L), any()))
                .thenReturn(ResponseEntity.ok(successResponse));

        mockMvc.perform(post("/api/loyalty/1/reports")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.programName").value("Test Program"));
    }
    @Test
    @WithMockUser(authorities = "REPORT_VIEW")
    void testGenerateLoyaltyReport_NotFound() throws Exception {
        ResponseObject notFound = new ResponseObject(404, "Loyalty program not found", null);
        Mockito.when(loyaltyReportService.generateReportResponse(eq(999L), any()))
                .thenReturn(ResponseEntity.status(404).body(notFound));

        mockMvc.perform(post("/api/loyalty/999/reports")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404)) // updated
                .andExpect(jsonPath("$.message").value("Loyalty program not found")); // same
    }







    @Test
    @WithMockUser(authorities = "REPORT_VIEW")
    void testGenerateLoyaltyReport_InternalServerError() throws Exception {
        ResponseObject errorResponse = new ResponseObject(500, "Error generating report: Simulated error", null);
        Mockito.when(loyaltyReportService.generateReportResponse(eq(1L), any()))
                .thenReturn(ResponseEntity.status(500).body(errorResponse));

        mockMvc.perform(post("/api/loyalty/1/reports")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.statusCode").value(500))  // <- FIXED
                .andExpect(jsonPath("$.message").value("Error generating report: Simulated error"));
    }


    @Configuration
    static class TestConfig {
        @Bean
        public LoyaltyReportService loyaltyReportService() {
            return Mockito.mock(LoyaltyReportService.class);
        }

        @Bean
        public LoyaltyReportController loyaltyReportController(LoyaltyReportService loyaltyReportService) {
            return new LoyaltyReportController(loyaltyReportService);
        }
    }
}
