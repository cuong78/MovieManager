import { useState } from 'react';
import {
    CreateShowtimeDetailRequest,
    ShowTimeDetailResponse
} from '../../interfaces/modules/showtimeDetail.ts';
import {
    apiCreateShowtimeDetail,
    apiDeleteShowtimeDetail,
    apiGetShowtimeDetailById,
    // apiUpdateShowtimeDetail,
    apiGetShowtimeDetailByMovieId,
    apiGetSeatByShowtimeDetailId,
    apiGetShowtimeDetails,
    apiGetShowtimeDetailByRoomId,
    apiGetShowtimeDetailByDate,
    apiGetShowtimeDetailByRoomIdAndDate
} from '../../apis/modules/apiShowtimeDetail.ts';
import { ShowTimeDetail } from '../../interfaces/modules/seat.ts';
import {apiGenerateShowtimes, ShowtimeGeneratorRequest} from "../../apis/modules/apiGenerateShowtimeDetail.ts";

// CRUD
export const useShowtimeDetailCRUD = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [showtimeDetail, setShowtimeDetail] = useState<ShowTimeDetailResponse | null>(null);

    const fetchShowtimeDetailById = async (id: string) => {
        try {
            setIsLoading(true);
            const response = await apiGetShowtimeDetailById(id);
            if (response) setShowtimeDetail(response);
            return response;
        } finally {
            setIsLoading(false);
        }
    };

    const createShowtimeDetail = async (data: CreateShowtimeDetailRequest, showtimeId: string) => {
        try {
            setIsLoading(true);
            return await apiCreateShowtimeDetail(data, showtimeId);
        } finally {
            setIsLoading(false);
        }
    };

    // const updateShowtimeDetail = async (id: string, data: CreateShowtimeDetailRequest) => {
    //     try {
    //         setIsLoading(true);
    //         return await apiUpdateShowtimeDetail(id, data);
    //     } finally {
    //         setIsLoading(false);
    //     }
    // };

    const deleteShowtimeDetail = async (id: string) => {
        try {
            setIsLoading(true);
            await apiDeleteShowtimeDetail(id);
        } finally {
            setIsLoading(false);
        }
    };

    return {
        isLoading,
        showtimeDetail,
        fetchShowtimeDetailById,
        createShowtimeDetail,
        // updateShowtimeDetail,
        deleteShowtimeDetail
    };
};

// FETCHING
export const useShowtimeDetail = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [showtimeDetails, setShowtimeDetails] = useState<ShowTimeDetailResponse[] | null>(null);
    const [showtimeSeats, setShowtimeSeats] = useState<ShowTimeDetail | null>(null);

    const fetchAllShowtimeDetails = async () => {
        try {
            setIsLoading(true);
            const response = await apiGetShowtimeDetails();
            if (response) setShowtimeDetails(response);
        } finally {
            setIsLoading(false);
        }
    };

    const fetchShowtimeDetailByMovieId = async (id: string) => {
        try {
            setIsLoading(true);
            const response = await apiGetShowtimeDetailByMovieId(id);
            if (response) setShowtimeDetails(response);
        } finally {
            setIsLoading(false);
        }
    };

    const fetchSeatByShowtimeDetailId = async (id: string) => {
        try {
            setIsLoading(true);
            const response = await apiGetSeatByShowtimeDetailId(id);
            if (response) setShowtimeSeats(response);
        } finally {
            setIsLoading(false);
        }
    };

    const fetchShowtimeDetailByRoomId = async (roomId: string) => {
        try {
            setIsLoading(true);
            const response = await apiGetShowtimeDetailByRoomId(roomId);
            if (response) setShowtimeDetails(response);
        } finally {
            setIsLoading(false);
        }
    };

    const fetchShowtimeDetailByDate = async (date: string) => {
        try {
            setIsLoading(true);
            const response = await apiGetShowtimeDetailByDate(date);
            if (response) {
                setShowtimeDetails(response)
                return response;
            }
            return null;
        } finally {
            setIsLoading(false);
        }
    };

    const fetchShowtimeDetailByRoomIdAndDate = async (roomId: string, date: string) => {
        try {
            setIsLoading(true);
            const response = await apiGetShowtimeDetailByRoomIdAndDate(roomId, date);
            if (response) setShowtimeDetails(response);
        } finally {
            setIsLoading(false);
        }
    };

    return {
        isLoading,
        showtimeDetails,
        showtimeSeats,
        fetchAllShowtimeDetails,
        fetchShowtimeDetailByMovieId,
        fetchSeatByShowtimeDetailId,
        fetchShowtimeDetailByRoomId,
        fetchShowtimeDetailByDate,
        fetchShowtimeDetailByRoomIdAndDate
    };
};

export const useShowtimeDetailList = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [showtimeDetails, setShowtimeDetails] = useState<ShowTimeDetailResponse[]>([]);

    const fetchAllShowtimeDetails = async () => {
        setIsLoading(true);
        const res = await apiGetShowtimeDetails();
        if (res) setShowtimeDetails(res);
        setIsLoading(false);
    };

    return {
        isLoading,
        showtimeDetails,
        fetchAllShowtimeDetails,
    };
};

export const useShowtimeGenerator = () => {
    const [isLoading, setIsLoading] = useState(false);

    const generateShowtime = async (data: ShowtimeGeneratorRequest) => {
        setIsLoading(true);
        const res = await apiGenerateShowtimes(data);
        setIsLoading(false);
        if (res) return true;
        return false;
    };

    return {
        isLoading,
        generateShowtime,
    };

}
