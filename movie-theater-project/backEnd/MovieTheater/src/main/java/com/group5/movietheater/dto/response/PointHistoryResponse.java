package com.group5.movietheater.dto.response;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointHistoryResponse {
    private Long scoreHistoryId;
    private String type;
    private Integer amount;
    private LocalDateTime dateTime;
    private Long userId;
    private String userFullName;
}
