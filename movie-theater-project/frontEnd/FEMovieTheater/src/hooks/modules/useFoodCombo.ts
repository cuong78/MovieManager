import {useState} from "react";
import {ComboResponse} from "../../interfaces/modules/food.ts";
import {apiDeleteFoodCombo, apiGetAllCombo} from "../../apis/modules/apiFoodCombo.ts";


export const useFoodCombo = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [combos, setCombos] = useState<ComboResponse[]>([]);

    const fetchAllCombo = async () => {
        setIsLoading(true)
        const response = await apiGetAllCombo();
        if (response) {
            setCombos(response);
        }
        setIsLoading(false);
    }

    const deleteCombo = async (id: string) => {
        setIsLoading(true);
        await apiDeleteFoodCombo(id);
        setIsLoading(false);
    };

    return {
        isLoading,
        combos,
        fetchAllCombo,
        deleteCombo
    }
}

