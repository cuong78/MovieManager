package com.group5.movietheater.dto.request;

import java.time.LocalDate;
import java.util.List;

import lombok.*;

@Getter
@Setter
@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class ShiftAvailabilityRequest {
    private LocalDate workDate;
    private List<Integer> availableShiftNumbers;
}
