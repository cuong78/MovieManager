export interface SeatResponse {
    seatId: number;
    showTimeDetailSeatId: number;
    seatNumber: string;
    seatType: SeatType;
    seatStatus: SeatStatus;
    price: number;
}

export type SeatType = 'NORMAL' | 'VIP' | 'COUPLE';
export type SeatStatus = 'AVAILABLE' | 'BOOKING' | 'UNAVAILABLE' | 'SELECTED';

export interface ShowTimeDetail {
    showtimeDetailId: number;
    movieTitle: string;
    cinemaRoomName: string;
    seatHang: number;
    seatCot: number;
    seats: SeatResponse[];
}

