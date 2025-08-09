import { toast } from "react-toastify";

export const foodCombosApi = new ApiService<
    ComboResponse,
    HandleComboRequest,
    HandleComboRequest>();


import { ApiService } from "./apiService.ts";
import {
    ComboResponse,
    HandleComboRequest
} from "../../interfaces/modules/food.ts";

const mainEndpoint = "/api/foodCombos";

export const apiCreateFoodCombo: (data: HandleComboRequest) => Promise<null>
    = async (data: HandleComboRequest) => {
        const response = await foodCombosApi.customPost(`${mainEndpoint}`, data);
        if (response?.statusCode === 201) {
            toast.success(response.message);
            return response.data;
        } else {
            toast.error(response?.message);
            return null;
        }
    }


export const apiUpdateCombo: (combo_id: string, data: HandleComboRequest) => Promise<void> = async (combo_id: string, data: HandleComboRequest) => {
    const response = await foodCombosApi.update(combo_id, data, mainEndpoint);
    if (response?.statusCode === 200) {
        toast.success(response.message);
    } else {
        toast.error(response?.message);
    }
}

export const apiGetComboById: (combo_id: string) => Promise<ComboResponse | null> = async (combo_id: string) => {
    const response = await foodCombosApi.customGet(`${mainEndpoint}/${combo_id}`);
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
}

export const apiGetAllCombo: () => Promise<ComboResponse[]>
    = async () => {
        const response = await foodCombosApi.customGet(`${mainEndpoint}/getAll`);
        if (response?.statusCode === 200) {
            return response.data;
        } else {
            toast.error(response?.message);
            return [];
        }
    }

export const apiDeleteFoodCombo: (combo_id: string) => Promise<void> = async (combo_id: string) => {
    const response = await foodCombosApi.customDelete(`${mainEndpoint}/${combo_id}`);
    if (response?.statusCode === 200) {
        toast.success(response.message);
    } else {
        toast.error(response?.message);
    }
}
