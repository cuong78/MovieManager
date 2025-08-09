package com.group5.movietheater.serviceimpl;


import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.group5.movietheater.dto.request.LoyaltyReportRequest;
import com.group5.movietheater.dto.response.LoyaltyReportResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.entity.Loyalty;
import com.group5.movietheater.exception.exceptions.NotFoundException;
import com.group5.movietheater.repository.LoyaltyReportRepository;
import com.group5.movietheater.repository.LoyaltyRepository;
import com.group5.movietheater.service.LoyaltyReportService;


import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LoyaltyReportServiceImpl implements LoyaltyReportService {

    private final LoyaltyReportRepository reportRepository;
    private final LoyaltyRepository loyaltyRepository;

    @Override
    public ResponseEntity<ResponseObject> generateReportResponse(Long loyaltyId, LoyaltyReportRequest request) {
        try {
            LoyaltyReportResponse report = generateReport(loyaltyId, request);
            return ResponseEntity.ok(
                    new ResponseObject(HttpStatus.OK.value(), "Report generated successfully", report));
        } catch (NotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ResponseObject(HttpStatus.NOT_FOUND.value(), e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseObject(
                            HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error generating report: " + e.getMessage(),
                            null));
        }
    }



    @Override
    public LoyaltyReportResponse generateReport(Long loyaltyId, LoyaltyReportRequest request) throws Exception {
        Loyalty loyalty = loyaltyRepository
                .findById(loyaltyId)
                .orElseThrow(() -> new NotFoundException("Loyalty program not found with id: " + loyaltyId));

        LocalDateTime startDateTime =
                request.getStartDate() != null ? request.getStartDate().atStartOfDay() : null;
        LocalDateTime endDateTime =
                request.getEndDate() != null ? request.getEndDate().atTime(LocalTime.MAX) : null;

        int totalMembers = reportRepository.countMembersByLoyalty(loyaltyId);

        // Lấy điểm tích lũy (EARNED)
        Long pointsEarnedRaw;
        if (startDateTime == null && endDateTime == null) {
            pointsEarnedRaw = reportRepository.getPointsEarnedByLoyalty(loyaltyId);
        } else {
            pointsEarnedRaw = reportRepository.getPointsEarnedByLoyalty(loyaltyId, startDateTime, endDateTime);
        }
        long pointsEarned = pointsEarnedRaw != null ? pointsEarnedRaw : 0L;

        // Lấy điểm đã sử dụng (USE_FOR_BOOKING), đang lưu là số âm nên cần đổi dấu
        Long pointsUsedRaw;
        if (startDateTime == null && endDateTime == null) {
            pointsUsedRaw = reportRepository.getPointsUsedByLoyalty(loyaltyId);
        } else {
            pointsUsedRaw = reportRepository.getPointsUsedByLoyalty(loyaltyId, startDateTime, endDateTime);
        }
        long pointsUsed = pointsUsedRaw != null ? -pointsUsedRaw : 0L;

        // Phân phối theo các tier
        Map<String, Long> tierDistribution = reportRepository.getTierDistributionByLoyalty(loyaltyId).stream()
                .collect(Collectors.toMap(arr -> (String) arr[0], arr -> (Long) arr[1]));

        return LoyaltyReportResponse.builder()
                .programName(loyalty.getProgramName())
                .totalMembers(totalMembers)
                .totalPointsEarned(pointsEarned)
                .totalPointsRedeemed(pointsUsed) // reuse trường cũ nếu bạn không đổi DTO
                .tierDistribution(tierDistribution)
                .build();
    }


}