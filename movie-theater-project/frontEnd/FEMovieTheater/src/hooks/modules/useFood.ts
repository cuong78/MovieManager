import { useState } from "react";
import { FoodResponse } from "../../interfaces/modules/food.ts";
import { apiGetAllFood, apiDeleteFood} from "../../apis/modules/apiFood.ts";

export const useFood = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [foods, setFoods] = useState<FoodResponse[]>([]);

    const fetchAllFoods = async () => {
        setIsLoading(true);
        const res = await apiGetAllFood();
        if (res) setFoods(res);
        setIsLoading(false);
    };

    const deleteFood = async (id: string) => {
        setIsLoading(true);
        await apiDeleteFood(id);
        setIsLoading(false);
    };

    return {
        isLoading,
        foods,
        fetchAllFoods,
        deleteFood,
    };
};

