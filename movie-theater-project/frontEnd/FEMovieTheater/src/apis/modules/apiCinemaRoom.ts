import { ApiService } from "./apiService";
import { CinemaRoomResponse, AddCinemaRoomRequest, UpdateCinemaRoomRequest } from "../../interfaces/modules/cinemaRoom.ts";
import { toast } from "react-toastify";

export const cinemaRoomApi = new ApiService<
    CinemaRoomResponse,
    CinemaRoomResponse,
    AddCinemaRoomRequest,
    UpdateCinemaRoomRequest>();

const mainEndpoint = "/api/cinema-room";

export const apiGetAllCinemaRooms: () => Promise<CinemaRoomResponse[] | null | undefined>
    = async () => {
        const response = await cinemaRoomApi.customGet(mainEndpoint);
        if (response?.statusCode === 200) {
            return response.data;
        } else {
            toast.error(response?.message);
            return null;
        }
    }

export const apiGetCinemaRoomById: (id: string) => Promise<CinemaRoomResponse | null | undefined>
    = async (id: string) => {
        const response = await cinemaRoomApi.getById(id, mainEndpoint);
        if (response?.statusCode === 200) {
            return response.data;
        } else {
            toast.error(response?.message);
            return null;
        }
    }

export const apiUpdateStatusCinemaRoom: (id: string) => Promise<CinemaRoomResponse | null | undefined>
    = async (id: string) => {
        const response = await cinemaRoomApi.customPatch(`${mainEndpoint}/${id}`);
        if (response?.statusCode === 200) {
            return response.data;
        } else {
            toast.error(response?.message);
            return null;
        }
    }

export const apiCreateCinemaRoom: (data: AddCinemaRoomRequest) => Promise<void>
    = async (data: AddCinemaRoomRequest) => {
        const response = await cinemaRoomApi.create(data, mainEndpoint);
        if (response?.statusCode === 200) {
            toast.success(response.message);
        } else {
            toast.error(response?.message);
        }
    }

export const apiUpdateCinemaRoom: (id: string, data: UpdateCinemaRoomRequest) => Promise<void>
    = async (id: string, data: UpdateCinemaRoomRequest) => {
        const response = await cinemaRoomApi.update(id, data, mainEndpoint);
        if (response?.statusCode === 200) {
            toast.success(response.message);
        } else {
            toast.error(response?.message);
        }
    }

export const apiGetCinemaRoomPageCount: (size: number) => Promise<number | null>
    = async (size: number) => {
        const response = await cinemaRoomApi.customGet(`${mainEndpoint}/page-count`, { size });
        if (response?.statusCode === 200) {
            return response.data;
        } else {
            toast.error(response?.message);
            return null;
        }
    }

export const apiGetRoomDetail: (id: string) => Promise<CinemaRoomResponse | null | undefined>
    = async (id: string) => {
        const response = await cinemaRoomApi.customGet(`${mainEndpoint}/detail/${id}`);
        if (response?.statusCode === 200) {
            return response.data;
        } else {
            toast.error(response?.message);
            return null;
        }
    }

export const apiDeleteCinemaRoom: (id: string) => Promise<void> = async (id: string) => {
    const response = await cinemaRoomApi.customPatch(`${mainEndpoint}/${id}`);
    if (response?.statusCode === 200) {
        toast.success(response.message);
    } else {
        toast.error(response?.message);
    }
}