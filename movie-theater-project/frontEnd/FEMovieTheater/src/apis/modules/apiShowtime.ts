import { ApiService } from "./apiService";
import { 
    ShowtimeResponse,
    UpdateShowtimeRequest,
    CreateShowtimeRequest,
    CreateShowtimeResponse
} from "../../interfaces/modules/showtime.ts";
import { toast } from "react-toastify";

export const showtimeApi = new ApiService<
    ShowtimeResponse,
    ShowtimeResponse,
    CreateShowtimeRequest,
    UpdateShowtimeRequest>();

const mainEndpoint = "/api/showtimes";

export const apiGetShowTimes: () => Promise<ShowtimeResponse[] | null | undefined>
    = async () => {
    const response = await showtimeApi.customGet(`${mainEndpoint}`); // No pagination parameters
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
}

export const apiCreateShowTime: (data: CreateShowtimeRequest) => Promise<CreateShowtimeResponse | null>
    = async (data: CreateShowtimeRequest) => {
    const response = await showtimeApi.create(data, mainEndpoint);
    if (response?.statusCode === 201) {
        toast.success(response.message);
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
}

export const apiGetShowtimeById: (id: string) => Promise<ShowtimeResponse | null | undefined>
    = async (id: string) => {

    const response = await showtimeApi.getById(id, mainEndpoint);
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
}

export const apiDeleteShowtime: (id: string) => Promise<void>
    = async (id: string) => {

    const response = await showtimeApi.delete(id, mainEndpoint);
    if (response?.statusCode === 200) {
        toast.success(response.message);
    } else {
        toast.error(response?.message);
    }
}

export const apiGetShowTimesByMovieId: (movieId: string) => Promise<ShowtimeResponse[] | null | undefined>
    = async (movieId: string) => {
    const response = await showtimeApi.customGet(`${mainEndpoint}/movie/${movieId}`);
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
}

export const apiGetShowTimesByCinemaRoomId: (roomId: string) => Promise<ShowtimeResponse[] | null | undefined>
    = async (roomId: string) => {

    const response = await showtimeApi.customGet(`${mainEndpoint}/cinema-room/${roomId}`); // Corrected endpoint
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
}

export const apiGetShowtimePageCount: (size: number) => Promise<number | null>
    = async (size: number) => {
    // Convert size to number to ensure it's in the format expected by the backend
    const numericSize = Number(size);
    if (isNaN(numericSize)) {
        toast.error("Invalid size parameter");
        return null;
    }

    const response = await showtimeApi.customGet(`${mainEndpoint}/page-count`, { size: numericSize });
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
}
