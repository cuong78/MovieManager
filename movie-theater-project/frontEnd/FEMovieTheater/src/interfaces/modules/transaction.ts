export interface TransactionResponse {
    transactionId: number;
    bookingId: string;
    movieTitle: string;
    transactionDate: string;
    userId: string;
    movieId: number;
    status: string;
    type: string;
    amount: number;
}

export interface TransactionSearchResponse {
    transactionId: number;
    bookingId: string;
    customerName: string;
    paymentMethod: string;
    amountPaid: number;
    paymentDate: string;
    status: string;
    errorMessage?: string;
}

export interface TransactionHistoryResponse {
    bookingId: string;
    paymentMethod: string;
    amountPaid: number;
    paymentDate: string;
    status: string;
}

export interface TransactionSearchRequest {
    email?: string;
    bookingId?: string;
    status?: string;
    fromDate?: string;
    toDate?: string;
}

export interface TransactionHistoryRequest {
    status?: string;
    fromDate?: string;
    toDate?: string;
} 