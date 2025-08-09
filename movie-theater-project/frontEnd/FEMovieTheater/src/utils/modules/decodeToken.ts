import { jwtDecode } from "jwt-decode";
import {DecodedToken} from "../../interfaces/modules/auth.ts"

export const decodeToken = (token: string | null) : DecodedToken | null => {
    if (!token) {
        return null;
    }
    try{
        return jwtDecode(token);
    } catch (error) {
        console.error("Invalid token", error);
        return null;
    }
}