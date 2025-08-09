import { useState } from 'react';
import {
    TransactionResponse,
    TransactionSearchResponse,
    TransactionHistoryResponse,
    TransactionSearchRequest,
    TransactionHistoryRequest
} from '../../interfaces/modules/transaction.ts';
import {
    apiGetAllTransactions,
    apiSearchTransactions
} from '../../apis/modules/apiTransaction.ts';

export const useTransaction = () => {
    const [transactions, setTransactions] = useState<TransactionSearchResponse[]>([]);
    const [isLoading, setIsLoading] = useState(false);
    const [total, setTotal] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [currentPage, setCurrentPage] = useState(1);

    const fetchAllTransactions = async () => {
        setIsLoading(true);
        const res = await apiGetAllTransactions();
        setTransactions(res as any);
        setIsLoading(false);
    };

    const searchTransactions = async (request: TransactionSearchRequest, page = 0, size = 10) => {
        setIsLoading(true);
        const res = await apiSearchTransactions(request, page, size);
        if (res) {
            setTransactions(res.transactions);
            setTotal(res.totalItems);
            setTotalPages(res.totalPages);
            setCurrentPage(res.currentPage + 1);
        }
        setIsLoading(false);
    };

    return {
        transactions,
        isLoading,
        total,
        totalPages,
        currentPage,
        fetchAllTransactions,
        searchTransactions,
    };
}; 