import { useState } from 'react';
import {
    ShowtimeResponse,
    CreateShowtimeRequest,
    CreateShowtimeResponse
} from '../../interfaces/modules/showtime.ts';
import {
    apiGetShowTimes,
    apiDeleteShowtime,
    apiGetShowTimesByMovieId,
    apiGetShowTimesByCinemaRoomId,
    apiCreateShowTime,
    apiGetShowtimeById,
    apiGetShowtimePageCount
} from '../../apis/modules/apiShowtime.ts';

export const useShowtimeList = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [showTimes, setShowTimes] = useState<ShowtimeResponse[]>([]);

    const fetchAllShowTimes = async () => {
        try {
            setIsLoading(true);
            const response = await apiGetShowTimes();
            if (response) {
                setShowTimes(response);
            }
        } finally {
            setIsLoading(false);
        }
    };

    const fetchShowTimesByMovieId = async (movieId: string) => {
        try {
            setIsLoading(true);
            const response = await apiGetShowTimesByMovieId(movieId);
            if (response) {
                setShowTimes(response);
            } else {
                setShowTimes([]);
            }
        } finally {
            setIsLoading(false);
        }
    };

    const fetchShowTimesByCinemaRoomId = async (roomId: string) => {
        try {
            setIsLoading(true);
            const response = await apiGetShowTimesByCinemaRoomId(roomId);
            if (response) {
                setShowTimes(response);
            } else {
                setShowTimes([]);
            }
        } finally {
            setIsLoading(false);
        }
    };

    return {
        isLoading,
        showTimes,
        fetchAllShowTimes,
        fetchShowTimesByMovieId,
        fetchShowTimesByCinemaRoomId
    };
};

export const useShowtimeCRUD = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [createdShowtime, setCreatedShowtime] = useState<CreateShowtimeResponse | null>(null);
    const [fetchedShowtime, setFetchedShowtime] = useState<ShowtimeResponse | null>(null);
    const [pageCount, setPageCount] = useState<number | null>(null);

    const createShowtime = async (data: CreateShowtimeRequest) => {
        try {
            setIsLoading(true);
            const response = await apiCreateShowTime(data);
            if (response) setCreatedShowtime(response);
            return response;
        } finally {
            setIsLoading(false);
        }
    };

    const deleteShowtime = async (showtimeId: string) => {
        try {
            setIsLoading(true);
            await apiDeleteShowtime(showtimeId);
        } finally {
            setIsLoading(false);
        }
    };

    const fetchShowtimeById = async (id: string) => {
        try {
            setIsLoading(true);
            const response = await apiGetShowtimeById(id);
            if (response) setFetchedShowtime(response);
            return response;
        } finally {
            setIsLoading(false);
        }
    };

    const fetchShowtimePageCount = async (size: number) => {
        try {
            setIsLoading(true);
            const response = await apiGetShowtimePageCount(size);
            if (response !== null) setPageCount(response);
            return response;
        } finally {
            setIsLoading(false);
        }
    };

    return {
        isLoading,
        createdShowtime,
        fetchedShowtime,
        pageCount,
        createShowtime,
        deleteShowtime,
        fetchShowtimeById,
        fetchShowtimePageCount
    };
};
