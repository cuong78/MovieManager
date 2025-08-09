export interface CreateShowtimeDetailRequest {
    basePrice: number | string;
    startTime: string;
}

export interface ShowTimeDetailResponse {
    showtimeDetailId: number;
    showtimeId: number;
    cinemaRoomId: number;
    movieId: number;
    basePrice: number;
    startTime: Date;
    endTime: Date;
    availableSeats: number;
    movieTitle: string;
    roomName: string;
}
