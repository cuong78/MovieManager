import { useState } from 'react';
import { CinemaRoomResponse, AddCinemaRoomRequest, UpdateCinemaRoomRequest } from '../../interfaces/modules/cinemaRoom.ts';
import { 
    apiGetAllCinemaRooms, 
    apiGetCinemaRoomById, 
    apiCreateCinemaRoom, 
    apiUpdateCinemaRoom, 
    apiGetCinemaRoomPageCount,
    apiGetRoomDetail,
    apiUpdateStatusCinemaRoom
} from '../../apis/modules/apiCinemaRoom.ts';

export const useCinemaRoomList = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [cinemaRooms, setCinemaRooms] = useState<CinemaRoomResponse[]>([]);
    const [totalPages, setTotalPages] = useState(0);

    const fetchAllCinemaRooms = async () => {
        try {
            setIsLoading(true);
            const response = await apiGetAllCinemaRooms();
            if (response) {
                setCinemaRooms(response);
            }
            
            // Get total pages (assuming pageCount is still needed for pagination component)
            const pageCount = await apiGetCinemaRoomPageCount(10);
            if (pageCount) {
                setTotalPages(pageCount);
            }
        } finally {
            setIsLoading(false);
        }
    };

    return {
        isLoading,
        cinemaRooms,
        totalPages,
        fetchAllCinemaRooms
    };
};

export const useCinemaRoomCRUD = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [cinemaRoomDetail, setCinemaRoomDetail] = useState<CinemaRoomResponse | null>(null);

    const fetchCinemaRoomDetail = async (cinemaRoomId: string) => {
        try {
            setIsLoading(true);
            const response = await apiGetCinemaRoomById(cinemaRoomId);
            if (response) {
                setCinemaRoomDetail(response);
            }
        } finally {
            setIsLoading(false);
        }
    };

    const fetchRoomDetail = async (cinemaRoomId: string) => {
        try {
            setIsLoading(true);
            const response = await apiGetRoomDetail(cinemaRoomId);
            if (response) {
                setCinemaRoomDetail(response);
            }
        } finally {
            setIsLoading(false);
        }
    };

    const createCinemaRoom = async (data: AddCinemaRoomRequest) => {
        try {
            setIsLoading(true);
            await apiCreateCinemaRoom(data);
        } finally {
            setIsLoading(false);
        }
    };

    const updateCinemaRoom = async (cinemaRoomId: string, data: UpdateCinemaRoomRequest) => {
        try {
            setIsLoading(true);
            await apiUpdateCinemaRoom(cinemaRoomId, data);
        } finally {
            setIsLoading(false);
        }
    };

    const updateCinemaRoomStatus = async (cinemaRoomId: string) => {
        try {
            setIsLoading(true);
            await apiUpdateStatusCinemaRoom(cinemaRoomId);
        } finally {
            setIsLoading(false);
        }
    };

    // Removed deleteCinemaRoom as there is no corresponding backend endpoint.

    return {
        isLoading,
        cinemaRoomDetail,
        updateCinemaRoomStatus,
        fetchCinemaRoomDetail,
        fetchRoomDetail,
        createCinemaRoom,
        updateCinemaRoom
    };
};