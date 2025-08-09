import {useState} from "react";
import {apiCreateVNPayUrl} from "../../apis/modules/apiPayment.ts";

export const usePayment = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [vnpayUrl, setVnPayUrl] = useState<string | null>(null);

    const fetchCreateVNPayUrl = async () => {
        try {
            setIsLoading(true);
            const response = await apiCreateVNPayUrl();
            if (response) {
                setVnPayUrl(response);
            }
        } finally {
            setIsLoading(false);
        }
    };

    return {
        isLoading,
        vnpayUrl,
        fetchCreateVNPayUrl
    }
}