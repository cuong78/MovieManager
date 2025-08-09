package com.group5.movietheater.dto.response;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoyaltyReportResponse {
    private String programName;
    private int totalMembers;
    private long totalPointsEarned;
    private long totalPointsRedeemed;
    private Map<String, Long> tierDistribution;

    @Data
    @Builder
    public static class ProgramStat {
        private String programName;
        private int membersCount;
        private long pointsEarned;
        private long pointsRedeemed;
    }
}
