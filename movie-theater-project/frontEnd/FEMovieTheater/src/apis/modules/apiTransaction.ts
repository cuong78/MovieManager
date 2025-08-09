import { TransactionResponse, TransactionSearchResponse, TransactionHistoryResponse, TransactionSearchRequest, TransactionHistoryRequest } from '../../interfaces/modules/transaction.ts';
import { ApiService } from './apiService';
import { toast } from 'react-toastify';

const mainEndpoint = '/api/transactions';
const transactionApi = new ApiService<TransactionResponse, TransactionResponse, any, any>();

// Admin APIs
export const apiGetAllTransactions = async (): Promise<TransactionResponse[]> => {
    const res = await transactionApi.customGet(`${mainEndpoint}/admin/all`);
    if (res?.statusCode === 200) {
        return res.data;
    } else {
        toast.error(res?.message);
        return [];
    }
};

export const apiGetTransactionsByMovie = async (movieId: number): Promise<TransactionResponse[]> => {
    const res = await transactionApi.customGet(`${mainEndpoint}/admin/by-movie/${movieId}`);
    if (res?.statusCode === 200) {
        return res.data;
    } else {
        toast.error(res?.message);
        return [];
    }
};

export const apiGetTransactionsByRoomAndDate = async (roomId: number, date: string): Promise<TransactionResponse[]> => {
    const res = await transactionApi.customGet(`${mainEndpoint}/admin/by-room-and-date?roomId=${roomId}&date=${date}`);
    if (res?.statusCode === 200) {
        return res.data;
    } else {
        toast.error(res?.message);
        return [];
    }
};

export const apiSearchTransactions = async (request: TransactionSearchRequest, page = 0, size = 10): Promise<{ transactions: TransactionSearchResponse[]; currentPage: number; totalPages: number; totalItems: number } | null> => {
    const params = new URLSearchParams();
    params.append('page', page.toString());
    params.append('size', size.toString());

    if (request.email) params.append('email', request.email);
    if (request.bookingId) params.append('bookingId', request.bookingId);
    if (request.status) params.append('status', request.status);
    if (request.fromDate) params.append('fromDate', request.fromDate);
    if (request.toDate) params.append('toDate', request.toDate);

    const res = await transactionApi.customGet(`${mainEndpoint}/transactions/search?${params.toString()}`);
    if (res?.statusCode === 200) {
        return res.data;
    } else {
        toast.error(res?.message);
        return null;
    }
};

// Member APIs
export const apiGetMyTransactions = async (): Promise<TransactionResponse[]> => {
    const res = await transactionApi.customGet(`${mainEndpoint}/my-transactions`);
    if (res?.statusCode === 200) {
        return res.data;
    } else {
        toast.error(res?.message);
        return [];
    }
};

export const apiGetMyTransactionsByMovie = async (movieId: number): Promise<TransactionResponse[]> => {
    const res = await transactionApi.customGet(`${mainEndpoint}/my-transactions/movie/${movieId}`);
    if (res?.statusCode === 200) {
        return res.data;
    } else {
        toast.error(res?.message);
        return [];
    }
};

export const apiGetMyTransactionHistory = async (request: TransactionHistoryRequest, page = 0, size = 10): Promise<{ transactions: TransactionHistoryResponse[]; currentPage: number; totalPages: number; totalItems: number } | null> => {
    const params = new URLSearchParams();
    params.append('page', page.toString());
    params.append('size', size.toString());

    const res = await transactionApi.customPost(`${mainEndpoint}/transactions/my-history?${params.toString()}`, request);
    if (res?.statusCode === 200) {
        return res.data;
    } else {
        // toast.error(res?.message);
        return null;
    }
}; 