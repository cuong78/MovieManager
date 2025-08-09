package com.group5.movietheater.dto.request;

import jakarta.validation.constraints.NotBlank;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CinemaRoomRequest {
    @NotBlank(message = "Room name is required")
    private String roomName;

    @NotBlank(message = "seatHang is required")
    private String seatHang;

    @NotBlank(message = "seatCot is required")
    private String seatCot;

    @NotBlank(message = "screenType is required")
    private String screenType; // sẽ parse thành enum trong service
}
