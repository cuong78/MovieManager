export interface ShowtimeResponse {
    showtimeId: number;
    movieId: number;
    movieTitle: string;
    cinemaRoomId: number;
    cinemaRoomName: string;
    deleted: boolean;
}

export interface CreateShowtimeRequest {
    movieId: string;
    cinemaRoomId: string;
}

export interface UpdateShowtimeRequest {
    cinemaRoomId: string;
    startTime: string;
    basePrice: string;
}

export interface CreateShowtimeResponse {
    showtimeId: number;
    movieId: number;
    movieTitle: string;
    cinemaRoomId: number;
    cinemaRoomName: string;
    deleted: boolean;
}
