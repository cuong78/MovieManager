import {useState} from "react";
import {apiCreateVietQrPayment} from "../../apis/modules/apiPayment.ts";

export const usePayment = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [qrData, setQrData] = useState<any>(null);

    const fetchCreateVietQrPayment = async () => {
        try {
            setIsLoading(true);
            const response = await apiCreateVietQrPayment();
            if (response) {
                setQrData(response);
            }
        } finally {
            setIsLoading(false);
        }
    };

    return {
        isLoading,
        qrData,
        fetchCreateVietQrPayment
    }
}