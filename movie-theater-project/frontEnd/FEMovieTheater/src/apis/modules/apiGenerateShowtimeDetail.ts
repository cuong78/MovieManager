import {ApiService} from "./apiService.ts";

export interface ShowtimeGeneratorRequest {
    movieIds: number[];
    dates: string[];
    basePrice: number;
}

const showtimeApi = new ApiService<any, any, ShowtimeGeneratorRequest, any>();
const mainEndpoint = "/api/showtimes";
import {toast} from "react-toastify";

export const apiGenerateShowtimes: (payload: ShowtimeGeneratorRequest) => Promise<boolean> =
    async (payload) => {
        const response = await showtimeApi.customPost(`${mainEndpoint}/generate`, payload);

        if (response?.statusCode === 200) {
            toast.success(response.message);
            return true;
        } else {
            toast.error(response?.message ?? "Lỗi khi tạo lịch chiếu");
            return false;
        }
    }
