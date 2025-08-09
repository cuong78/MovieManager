export interface SearchTicketResponse {
    id: string;
    name_en: string;
    name_vn: string;
    screen: string;
    date: Date;
    time: string;
    seat: string;
    price: number;
}

export interface TicketBookingResponse {
    id: string;
    identity_card: string;
    phone_number: string;
    movie_name_vn: string;
    time: string;
    date: Date;
    seat: string;
    status: string;
}

export interface MemberResponse {
    id: string;
    member_id: string;
    identity_card: string;
    full_name: string;
    phone_number: string;
    score: number;
}