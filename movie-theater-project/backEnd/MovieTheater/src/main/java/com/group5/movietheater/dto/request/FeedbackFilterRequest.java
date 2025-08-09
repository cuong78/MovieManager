package com.group5.movietheater.dto.request;

import java.time.LocalDate;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class FeedbackFilterRequest {
    private String rating;
    private LocalDate fromDate;
    private LocalDate toDate;
}
