package com.group5.movietheater.mapper;

import java.util.List;
import com.group5.movietheater.dto.response.CinemaRoomResponse;
import com.group5.movietheater.entity.CinemaRoom;
import com.group5.movietheater.entity.Seat;

import com.group5.movietheater.enums.SeatType;

public class CinemaRoomMapper {

    public static CinemaRoomResponse toCinemaRoomResponse(CinemaRoom cinemaRoom) {
        if (cinemaRoom == null) return null;

        List<Seat> seats = cinemaRoom.getSeats();
        int totalSeats = seats.size();
        int totalVipSeats = (int)
                seats.stream().filter(seat -> seat.getType() == SeatType.VIP).count();
        int totalNormalSeats = totalSeats - totalVipSeats;

        return CinemaRoomResponse.builder()
                .id(cinemaRoom.getCinemaRoomId())
                .roomName(cinemaRoom.getRoomName())
                .screenType(String.valueOf(cinemaRoom.getScreenType()))
                .seatHang(cinemaRoom.getSeatHang())
                .seatCot(cinemaRoom.getSeatCot())
                .totalSeats(String.valueOf(totalSeats))
                .totalVipSeats(String.valueOf(totalVipSeats))
                .totalNormalSeats(String.valueOf(totalNormalSeats))
                .deleted(cinemaRoom.isDeleted())
                .build();
    }

}
