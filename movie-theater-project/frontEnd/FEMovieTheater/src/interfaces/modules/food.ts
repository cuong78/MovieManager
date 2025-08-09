import { FoodItemRequest } from "./booking";

export interface FoodResponse {
    foodItemId: number;
    name: string;
    price: number;
    quantityAvailable: number;
    imageUrl: string;
    purchasePrice?: number;
    purchaseDate?: string;
}

export interface HandleFoodRequest {
    name: string;
    price: number;
    quantityAvailable: number;
    purchasePrice: number;
    imageUrl?: string;
}

export interface FoodItemUpdateRequest {
    name: string;
    price: number;
    quantityToAdd: number;
    purchasePrice: number;
    imageUrl?: string;
}

export interface FoodItemReponse {
    foodItemId: number;
    name: string;
    quantity: number;
}

export interface ComboResponse {
    items: FoodItemReponse[];
    comboId: number;
    name: string;
    price: number;
    limitedQuantity: boolean;
    quantityAvailable: number;
    description: string | null;
    imageUrl: string;
}

export interface HandleComboRequest {
    name: string;
    price: number;
    limitedQuantity: boolean;
    quantityAvailable: number;
    items: FoodItemRequest[];
    description?: string;
    imageUrl?: string;
}

export interface SelectedFoodItems {
    foodItem: FoodResponse;
    quantity: number;
}

export interface SelectedFoodCombos {
    foodCombo: ComboResponse;
    quantity: number;
}