export interface CinemaRoomResponse {
    id: string;
    roomName: string;
    seatHang: string;
    seatCot: string;
    screenType: string;
    totalSeats: string;
    totalNormalSeats: string;
    totalVipSeats: string;
    emptyNormalSeats: string;
    emptyVipSeats: string;
}

export interface CinemaRoomRequest {
    roomName: string;
    seatHang: string;
    seatCot: string;
    screenType: string;
}

export interface CinemaRoomListResponse {
    list: CinemaRoomResponse[];
}

export interface AddCinemaRoomRequest {
    roomName: string;
    seatHang: string;
    seatCot: string;
    screenType: string;
}

export interface UpdateCinemaRoomRequest {
    roomName: string;
    seatHang: string;
    seatCot: string;
    screenType: string;
}