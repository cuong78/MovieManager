import { toast } from "react-toastify";

export const foodItemsApi = new ApiService<
    FoodResponse,
    HandleFoodRequest,
    FoodItemUpdateRequest>();


import { ApiService } from "./apiService.ts";
import { FoodResponse, HandleFoodRequest, FoodItemUpdateRequest } from "../../interfaces/modules/food.ts";

const mainEndpoint = "/api/foodItems";

export const apiCreateFood: (data: HandleFoodRequest) => Promise<null>
    = async (data: HandleFoodRequest) => {
        const response = await foodItemsApi.customPost(`${mainEndpoint}`, data);
        if (response?.statusCode === 201) {
            toast.success(response.message);
            return response.data;
        } else {
            toast.error(response?.message);
            return null;
        }
    }


export const apiUpdateFood: (food_id: string, data: FoodItemUpdateRequest) => Promise<void> = async (food_id: string, data: FoodItemUpdateRequest) => {
    const response = await foodItemsApi.update(food_id, data, mainEndpoint);
    if (response?.statusCode === 200) {
        toast.success(response.message);
    } else {
        toast.error(response?.message);
    }
}

export const apiGetFoodById: (food_id: string) => Promise<FoodResponse | null> = async (food_id: string) => {
    const response = await foodItemsApi.customGet(`${mainEndpoint}/${food_id}`);
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
}

export const apiDeleteFood: (food_id: string) => Promise<void> = async (food_id: string) => {
    const response = await foodItemsApi.customDelete(`${mainEndpoint}/${food_id}`);
    if (response?.statusCode === 200) {
        toast.success(response.message);
    } else {
        toast.error(response?.message);
    }
}

export const apiGetAllFood: () => Promise<FoodResponse[]>
    = async () => {
        const response = await foodItemsApi.customGet(`${mainEndpoint}/getAll`);
        if (response?.statusCode === 200) {
            return response.data;
        } else {
            toast.error(response?.message);
            return [];
        }
    }
