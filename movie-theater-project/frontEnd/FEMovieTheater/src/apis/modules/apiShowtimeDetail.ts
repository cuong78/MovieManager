import { ApiService } from "./apiService";
import {
    CreateShowtimeDetailRequest,
    ShowTimeDetailResponse
} from "../../interfaces/modules/showtimeDetail.ts";
import { toast } from "react-toastify";
import {ShowTimeDetail} from "../../interfaces/modules/seat.ts";

export const showtimeDetailApi = new ApiService<
    ShowTimeDetailResponse,
    ShowTimeDetailResponse,
    CreateShowtimeDetailRequest,
    any
>();

const mainEndpoint = "/api/showtime-details";


export const apiGetShowtimeDetailById: (id: string) => Promise<ShowTimeDetailResponse | null | undefined>
    = async (id: string) => {

    const response = await showtimeDetailApi.getById(id, mainEndpoint);
    if (response?.statusCode === 200) {
        // console.log("apiGetShowtimeDetailById response:", response.data);
        return response.data;
    } else {
        // toast.error(response?.message);
        return null;
    }
}

export const apiCreateShowtimeDetail: (data: CreateShowtimeDetailRequest, showtimeId: string) => Promise<ShowTimeDetailResponse | null>
    = async (data: CreateShowtimeDetailRequest, showtimeId: string) => {
    const response = await showtimeDetailApi.customPost(`${mainEndpoint}/${showtimeId}`, data);
    if (response?.statusCode === 201) {
        toast.success(response.message);
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
}


export const apiDeleteShowtimeDetail: (id: string) => Promise<void>
    = async (id: string) => {

    const response = await showtimeDetailApi.delete(id, mainEndpoint);
    if (response?.statusCode === 200) {
        toast.success(response.message);
    } else {
        toast.error(response?.message);
    }
}

// export const apiUpdateShowtimeDetail: (id: string, data: CUShowtimeDetailRequest) => Promise<ShowTimeDetailResponse | null>
//     = async (id: string, data: CUShowtimeDetailRequest) => {
//
//     const response = await showtimeDetailApi.customPut(`${mainEndpoint}/${id}`, data);
//     if (response?.statusCode === 200) {
//         toast.success(response.message);
//         return response.data;
//     } else {
//         toast.error(response?.message);
//         return null;
//     }
// }

export const apiGetShowtimeDetails: () => Promise<ShowTimeDetailResponse[] | null>
    = async () => {
    const response = await showtimeDetailApi.customGet(`${mainEndpoint}`);
    if (response?.statusCode === 200) {
        // toast.success(response.message);
        return response.data;
    } else {
        // toast.error(response?.message);
        return null;
    }
}

export const apiGetSeatByShowtimeDetailId: (id: string) => Promise<ShowTimeDetail | null>
    = async (id: string) => {
    const response = await showtimeDetailApi.customGet(`${mainEndpoint}/${id}/seats`);
    if (response?.statusCode === 200) {
        // toast.success(response.message);
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
}

export const apiGetShowtimeDetailByRoomIdAndDate: (roomId: string, date: string) => Promise<ShowTimeDetailResponse[] | null>
    = async (roomId: string, date: string) => {
    const response = await showtimeDetailApi.customGet(`${mainEndpoint}/room/${roomId}/date/${date}`);
    if (response?.statusCode === 200) {
        // toast.success(response.message);
        return response.data;
    } else {
        // toast.error(response?.message);
        return null;
    }
}

export const apiGetShowtimeDetailByMovieId: (id: string) => Promise<ShowTimeDetailResponse[] | null>
    = async (id: string) => {
    const response = await showtimeDetailApi.customGet(`${mainEndpoint}/movie/${id}`);
    if (response?.statusCode === 200) {
        // toast.success(response.message);
        return response.data;
    } else {
        // toast.error(response?.message);
        return null;
    }
}

export const apiGetShowtimeDetailByDate: (date: string) => Promise<ShowTimeDetailResponse[] | null>
    = async (date: string) => {
    const response = await showtimeDetailApi.customGet(`${mainEndpoint}/date/${date}`);
    if (response?.statusCode === 200) {
        // toast.success(response.message);
        return response.data;
    } else {
        // toast.error(response?.message);
        return null;
    }
}

export const apiGetShowtimeDetailByRoomId: (roomId: string) => Promise<ShowTimeDetailResponse[] | null>
    = async (roomId: string) => {
    const response = await showtimeDetailApi.customGet(`${mainEndpoint}/cinema-room/${roomId}`);
    if (response?.statusCode === 200) {
        // toast.success(response.message);
        return response.data;
    } else {
        // toast.error(response?.message);
        return null;
    }
}