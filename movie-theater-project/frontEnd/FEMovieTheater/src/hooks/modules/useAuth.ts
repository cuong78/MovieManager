import { useState } from "react";
import { useAuthContext } from "../../context/AuthContext.tsx";
import { useNavigate } from "react-router-dom";
import { LoginRequest, LoginResponse, RegisterRequest } from "../../interfaces/modules/auth.ts";
import { apiForgotPassword, apiGoogleLogin, apiLogin, apiRegister } from "../../apis/modules/apiAuth.ts";
import { toast } from "react-toastify";

export const useLogin = () => {
    const [formData, setFormData] = useState<LoginRequest>({
        username: '',
        password: ''
    });

    const { handleDecodeToken } = useAuthContext();
    const [errors, setErrors] = useState<{ username?: string; password?: string }>({});
    const navigate = useNavigate();
    const [isLoading, setIsLoading] = useState<boolean>(false);

    const validateForm = () => {
        const newErrors: { username?: string; password?: string } = {};
        let isValid = true;

        if (!formData.username.trim()) {
            newErrors.username = 'Username is required';
            isValid = false;
        }
        if (!formData.password.trim()) {
            newErrors.password = 'Password is required';
            isValid = false;
        }
        if (formData.password.length < 6) {
            newErrors.password = 'Password must be at least 6 characters';
            isValid = false;
        }
        setIsLoading(isValid);
        setErrors(newErrors);
        return isValid;
    };

    const handleLogin = async () => {
        setIsLoading(true);
        if (!validateForm()) return;
        const response = await apiLogin({ username: formData.username, password: formData.password });
        checkLoginValid(response);
        setIsLoading(false);
    }

    const handleGoogleLogin = async (idToken: string) => {
        setIsLoading(true);
        setErrors({});
        const response = await apiGoogleLogin(idToken);
        checkLoginValid(response);
        setIsLoading(false);
    }

    const checkLoginValid = (response: LoginResponse | null) => {
        if (response?.token && response?.refreshToken) {
            setIsLoading(false);
            if (handleDecodeToken(response.token, response.refreshToken)) {
                // Chuyển hướng đến RedirectPage để xử lý navigation
                navigate('/redirect');
            } else {
                toast.error("Invalid Token...");
            }
        }
    }

    return {
        formData,
        errors,
        isLoading,
        setFormData,
        handleLogin,
        handleGoogleLogin
    }
}

export const useRegister = () => {
    const [formData, setFormData] = useState<RegisterRequest>({
        username: '',
        password: '',
        confirmPassword: '',
        fullName: '',
        dateOfBirth: '',
        gender: 'MALE',
        email: '',
        identityCard: '',
        phone: '',
        address: ''
    });
    const [errors, setErrors] = useState<Partial<Record<keyof RegisterRequest, string>>>({});
    const navigate = useNavigate();
    const [isLoading, setIsLoading] = useState<boolean>(false);

    const validateForm = () => {
        const newErrors: Partial<Record<keyof RegisterRequest, string>> = {};
        let isValid = true;

        if (!formData.username.trim()) {
            newErrors.username = 'Username is required';
            isValid = false;
        } else if (formData.username.length < 3) {
            newErrors.username = 'Username must be at least 3 characters';
            isValid = false;
        }

        if (!formData.password) {
            newErrors.password = 'Password is required';
            isValid = false;
        } else if (formData.password.length < 6) {
            newErrors.password = 'Password must be at least 6 characters';
            isValid = false;
        }

        if (formData.password !== formData.confirmPassword) {
            newErrors.confirmPassword = 'Passwords do not match';
            isValid = false;
        }

        if (!formData.fullName.trim()) {
            newErrors.fullName = 'Full name is required';
            isValid = false;
        }

        if (!formData.dateOfBirth) {
            newErrors.dateOfBirth = 'Date of birth is required';
            isValid = false;
        }

        if (!formData.email.trim()) {
            newErrors.email = 'Email is required';
            isValid = false;
        } else if (!/\S+@\S+\.\S+/.test(formData.email)) {
            newErrors.email = 'Email is invalid';
            isValid = false;
        }

        if (!formData.identityCard.trim()) {
            newErrors.identityCard = 'Identity card number is required';
            isValid = false;
        } else if (!/^\d+$/.test(formData.identityCard)) {
            newErrors.identityCard = 'Identity card must contain only numbers';
            isValid = false;
        }

        if (!formData.phone.trim()) {
            newErrors.phone = 'Phone number is required';
            isValid = false;
        } else if (!/^\d+$/.test(formData.phone)) {
            newErrors.phone = 'Phone must contain only numbers';
            isValid = false;
        }

        if (!formData.address.trim()) {
            newErrors.address = 'Address is required';
            isValid = false;
        }
        setIsLoading(isValid);
        setErrors(newErrors);
        return isValid;
    };

    const handleRegister = async () => {
        if (!validateForm()) return;
        const response = await apiRegister(formData);
        setIsLoading(false);
        if (response) {
            toast.success("Đăng ký tài khoản thành công.");
            navigate('/login')
        }
    }

    return {
        formData,
        errors,
        isLoading,
        setFormData,
        handleRegister
    }
}

export const useForgotPassword = () => {
    const [isLoading, setIsLoading] = useState<boolean>(false);

    const forgotPassword = async (email: string) => {
        setIsLoading(true);
        const response = await apiForgotPassword(email);
        setIsLoading(false);
        if (response) {
            return true;
        }
        return false;

    };

    return {
        isLoading,
        forgotPassword
    }
}