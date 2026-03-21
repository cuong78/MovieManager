

export interface BookingSeatsRequest {
    showtimeDetailId: number;
    seatIds: number[];
}

export interface FoodItemRequest {
    foodItemId: number;
    quantity: number;
}

export interface FoodComboRequest {
    comboId: number;
    quantity: number;
}

export interface BookingFoodsRequest {
    foodItems: FoodItemRequest[];
    foodCombos: FoodComboRequest[];
}

export interface BookingStatusResponse {
    confirmExpiryTime: string;
    remainingMinutes: number;
    bookingId: string;
    totalPrice: number;
}

export interface BookingDetailResponse {
    bookingId: string;
    movieName: string;
    screen: string;
    date: string; // định dạng ISO (yyyy-mm-dd)
    time: string; // định dạng ISO thời gian (hh:mm:ss.ssssss)
    seats: Seats[]; // danh sách tên ghế
    foodItems: FoodItem[];
    foodCombos: FoodCombo[];
    totalPrice: number;
}

export interface Seats {
    seatId: string;
    seatNumber: string;
    type: 'NORMAL' | 'VIP';
    price: number;
}

export interface MyBookingResponse {
    seatNumbers: string[];
    bookingDate: string;
    movieId: number;
    showtimeDetailId: number;
    bookingId: string;
    status: 'PAID' | 'EXPIRED' | 'PENDING' | 'CANCELED' | 'CONFIRMED' | 'USED' | 'FULFILLED';
    cinemaRoomId: number;
    totalPrice: number;
}

export interface BookingDetailLastestResponse {
    bookingId: string;
    bookingDate: string;
    paidDate: string;
    totalPrice: number;
    subtotal: number;
    status: "PAID" | "UNPAID" | "CANCELLED"; // tùy bạn mở rộng nếu có thêm
    tickets: Seats[];
    foodItems: FoodItem[];
    foodCombos: FoodCombo[];
    movieInfo: MovieInfo;
    transaction: Transaction;
    promotion?: Promotion; // optional vì có thể không phải booking nào cũng có
}

export interface FoodItem {
    id: number;
    name: string;
    quantity: number;
    unitPrice: number;
    totalPrice: number;
    imageUrl: string;
}

export interface FoodCombo {
    id: number;
    name: string;
    description: string;
    quantity: number;
    unitPrice: number;
    totalPrice: number;
    imageUrl: string;
}

export interface MovieInfo {
    movieId: number;
    movieTitle: string;
    startTime: string;
    roomName: string;
}

export interface Transaction {
    transactionId: number;
    paymentMethod: "VIETQR" | "VNPay" | "Momo" | "Cash"; // tuỳ app bạn hỗ trợ
    paymentDate: string;
}

export interface Promotion {
    discount: number;
    name: string;
}

export type BookingQRCodeResponse = Blob;

export interface VerifyBookingResponse {
    statusCode: number;
    message: string;
    data: any;
}

export interface ScanBookingResponse {
    statusCode: number;
    message: string;
    data: any;
}
