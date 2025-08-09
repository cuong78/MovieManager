package com.group5.movietheater.serviceimpl;

import com.group5.movietheater.dto.request.LoyaltyReportRequest;
import com.group5.movietheater.dto.response.LoyaltyReportResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.entity.Loyalty;
import com.group5.movietheater.exception.exceptions.NotFoundException;
import com.group5.movietheater.repository.LoyaltyReportRepository;
import com.group5.movietheater.repository.LoyaltyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LoyaltyReportServiceImplTest {
    @Mock
    private LoyaltyReportRepository reportRepository;
    @Mock
    private LoyaltyRepository loyaltyRepository;
    @InjectMocks
    private LoyaltyReportServiceImpl loyaltyReportService;

    private Loyalty loyalty;

    @BeforeEach
    void setUp() {
        loyalty = new Loyalty();
        loyalty.setId(1L);
        loyalty.setProgramName("Test Program");
    }

    @Test
    void generateReportResponse_Success() throws Exception {
        LoyaltyReportRequest request = new LoyaltyReportRequest();
        LoyaltyReportResponse report = LoyaltyReportResponse.builder().programName("Test").build();
        // Không cần spy, chỉ cần override generateReport như dưới
        LoyaltyReportServiceImpl realService = new LoyaltyReportServiceImpl(reportRepository, loyaltyRepository) {
            @Override
            public LoyaltyReportResponse generateReport(Long loyaltyId, LoyaltyReportRequest request) { return report; }
        };
        ResponseEntity<ResponseObject> response = realService.generateReportResponse(1L, request);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Report generated successfully", response.getBody().getMessage());
        assertEquals(report, response.getBody().getData());
    }

    @Test
    void generateReportResponse_NotFoundException() throws Exception {
        LoyaltyReportRequest request = new LoyaltyReportRequest();
        LoyaltyReportServiceImpl realService = new LoyaltyReportServiceImpl(reportRepository, loyaltyRepository) {
            @Override
            public LoyaltyReportResponse generateReport(Long loyaltyId, LoyaltyReportRequest request) throws Exception {
                throw new NotFoundException("Not found");
            }
        };
        ResponseEntity<ResponseObject> response = realService.generateReportResponse(1L, request);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Not found", response.getBody().getMessage());
        assertNull(response.getBody().getData());
    }

    @Test
    void generateReportResponse_OtherException() throws Exception {
        LoyaltyReportRequest request = new LoyaltyReportRequest();
        LoyaltyReportServiceImpl realService = new LoyaltyReportServiceImpl(reportRepository, loyaltyRepository) {
            @Override
            public LoyaltyReportResponse generateReport(Long loyaltyId, LoyaltyReportRequest request) throws Exception {
                throw new RuntimeException("Unexpected error");
            }
        };
        ResponseEntity<ResponseObject> response = realService.generateReportResponse(1L, request);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Error generating report: Unexpected error"));
        assertNull(response.getBody().getData());
    }

    @Test
    void generateReport_Success_NullDates() throws Exception {
        LoyaltyReportRequest request = new LoyaltyReportRequest();
        when(loyaltyRepository.findById(1L)).thenReturn(Optional.of(loyalty));
        when(reportRepository.countMembersByLoyalty(1L)).thenReturn(5);
        when(reportRepository.getPointsEarnedByLoyalty(1L)).thenReturn(100L);
        when(reportRepository.getPointsUsedByLoyalty(1L)).thenReturn(-30L);
        when(reportRepository.getTierDistributionByLoyalty(1L)).thenReturn(List.of(new Object[]{"Gold", 3L}, new Object[]{"Silver", 2L}));
        LoyaltyReportResponse response = loyaltyReportService.generateReport(1L, request);
        assertEquals("Test Program", response.getProgramName());
        assertEquals(5, response.getTotalMembers());
        assertEquals(100L, response.getTotalPointsEarned());
        assertEquals(30L, response.getTotalPointsRedeemed());
        assertEquals(2, response.getTierDistribution().size());
        assertEquals(3L, response.getTierDistribution().get("Gold"));
        assertEquals(2L, response.getTierDistribution().get("Silver"));
    }

    @Test
    void generateReport_Success_WithDates() throws Exception {
        LoyaltyReportRequest request = new LoyaltyReportRequest();
        request.setStartDate(LocalDate.of(2024, 1, 1));
        request.setEndDate(LocalDate.of(2024, 1, 31));
        when(loyaltyRepository.findById(1L)).thenReturn(Optional.of(loyalty));
        when(reportRepository.countMembersByLoyalty(1L)).thenReturn(10);
        when(reportRepository.getPointsEarnedByLoyalty(eq(1L), any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(200L);
        when(reportRepository.getPointsUsedByLoyalty(eq(1L), any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(-50L);
        when(reportRepository.getTierDistributionByLoyalty(1L)).thenReturn(List.of(new Object[]{"Gold", 7L}, new Object[]{"Bronze", 3L}));
        LoyaltyReportResponse response = loyaltyReportService.generateReport(1L, request);
        assertEquals("Test Program", response.getProgramName());
        assertEquals(10, response.getTotalMembers());
        assertEquals(200L, response.getTotalPointsEarned());
        assertEquals(50L, response.getTotalPointsRedeemed());
        assertEquals(2, response.getTierDistribution().size());
        assertEquals(7L, response.getTierDistribution().get("Gold"));
        assertEquals(3L, response.getTierDistribution().get("Bronze"));
    }

    @Test
    void generateReport_LoyaltyNotFound() {
        LoyaltyReportRequest request = new LoyaltyReportRequest();
        when(loyaltyRepository.findById(2L)).thenReturn(Optional.empty());
        NotFoundException ex = assertThrows(NotFoundException.class, () -> loyaltyReportService.generateReport(2L, request));
        assertEquals("Loyalty program not found with id: 2", ex.getMessage());
    }

    @Test
    void generateReport_TierDistributionEmpty() throws Exception {
        LoyaltyReportRequest request = new LoyaltyReportRequest();
        when(loyaltyRepository.findById(1L)).thenReturn(Optional.of(loyalty));
        when(reportRepository.countMembersByLoyalty(1L)).thenReturn(0);
        when(reportRepository.getPointsEarnedByLoyalty(1L)).thenReturn(null);
        when(reportRepository.getPointsUsedByLoyalty(1L)).thenReturn(null);
        when(reportRepository.getTierDistributionByLoyalty(1L)).thenReturn(Collections.emptyList());
        LoyaltyReportResponse response = loyaltyReportService.generateReport(1L, request);
        assertEquals("Test Program", response.getProgramName());
        assertEquals(0, response.getTotalMembers());
        assertEquals(0L, response.getTotalPointsEarned());
        assertEquals(0L, response.getTotalPointsRedeemed());
        assertTrue(response.getTierDistribution().isEmpty());
    }
}
