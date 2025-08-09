package com.group5.movietheater.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.group5.movietheater.dto.request.ExpenseReportRequest;
import com.group5.movietheater.dto.response.FileDownloadDTO;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.ExpenseReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.charset.StandardCharsets;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class ExpenseReportControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ExpenseReportService expenseReportService;

    @InjectMocks
    private ExpenseReportController expenseReportController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(expenseReportController).build();
    }

    @Test
    void testGenerateExpenseReport() throws Exception {
        ExpenseReportRequest request = new ExpenseReportRequest(); // Add fields if needed
        ResponseObject response = new ResponseObject(200, "Success", "Report generated");

        when(expenseReportService.generateExpenseReport(any(ExpenseReportRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/expense-reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data").value("Report generated"));
    }


}
