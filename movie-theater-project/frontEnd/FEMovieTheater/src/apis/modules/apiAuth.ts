import { LoginRequest, LoginResponse, RegisterRequest } from "../../interfaces/modules/auth.ts";
import { ApiResponse } from "../../interfaces/modules/apiResponse.ts";
import AxiosInstance from "../../utils/modules/axiosInstance.ts";
import { toast } from "react-toastify";

export const apiRegister = async (userData: RegisterRequest): Promise<boolean> => {
  try {
    const response = await AxiosInstance.post('/api/register', userData);
    return response.data.statusCode === 200;
  } catch (error: any) {
    toast.error(error.response?.data?.message);
    return false;
  }
};

export const apiLogin = async (data: LoginRequest): Promise<LoginResponse | null> => {
  try {
    const response = await AxiosInstance.post<ApiResponse<LoginResponse>>('/api/login', data);
    if (response.data.statusCode === 200) {
      return response.data.data;
    }
    return null;
  } catch (error: any) {
    toast.error(error.response?.data?.message);
    return null;
  }
};

export const apiRefreshToken = async (refreshToken: string): Promise<LoginResponse | null> => {
  try {
    const response = await AxiosInstance.post<ApiResponse<LoginResponse>>('/api/refresh-token', { refreshToken });
    if (response.data.statusCode === 200 && response.data.data) {
      return response.data.data
    }
    return null;
  } catch (error) {
    return null;
  }
};

export const apiForgotPassword = async (email: string): Promise<boolean> => {
  try {
    const response = await AxiosInstance.post<ApiResponse<null>>('/api/forgot-password', { email });
    if (response.data.statusCode === 200) {
      toast.success(response.data.message);
      return true;
    }
    return false;
  } catch (error: any) {
    toast.error(error.response?.data?.message || 'Failed to send reset password email');
    return false;
  }
};

export const apiResetPassword = async (token: string, newPassword: string): Promise<boolean> => {
  try {
    const response = await AxiosInstance.post<ApiResponse<null>>(`/api/reset-password`, { token, newPassword });
    if (response.data.statusCode === 200) {
      return true;
    } else {
      toast.error(response.data.message);
      return false;
    }
  } catch (error: any) {
    return false;
  }
};

// Logout
export const apiLogout = async (): Promise<boolean> => {
  try {
    const response = await AxiosInstance.post<ApiResponse<null>>('/api/logout');
    if (response.data.statusCode === 200) {
      localStorage.removeItem('token');
      return true;
    }
    return false;
  } catch (error: any) {
    return false;
  }
};

export const apiGoogleLogin = async (idToken: string): Promise<LoginResponse | null> => {
  try {
    const response = await AxiosInstance.post<ApiResponse<LoginResponse>>('/api/google-login', { idToken });
    if (response.data.statusCode === 200 && response.data.data) {
      return response.data.data;
    }
    return null;
  } catch (error: any) {
    return null;
  }
};

export const apiVerifyEmail = async (verifyCode: string): Promise<boolean> => {
  try {
    const response = await AxiosInstance.post<ApiResponse<null>>(`/api/verify?token=${verifyCode}`,);
    if (response.data.statusCode === 200) {
      toast.success(response.data.message);
      return true;
    }
    return false;
  } catch (error: any) {
    toast.error(error.response?.data?.message);
    return false;
  }
};

export const apiFacebookLogin = async (accessToken: string): Promise<LoginResponse | null> => {
  try {
    const response = await AxiosInstance.post<ApiResponse<LoginResponse>>('/api/facebook-login', { accessToken });
    if (response.data.statusCode === 200) {
      return response.data.data;
    }
    return null;
  } catch (error: any) {
    toast.error(error.response?.data?.message || 'Facebook login failed');
    return null;
  }
};

export const apiOauth2Success = async (): Promise<LoginResponse | null> => {
  try {
    const response = await AxiosInstance.get<ApiResponse<LoginResponse>>('/api/oauth2/success');
    if (response.data.statusCode === 200) {
      return response.data.data;
    }
    return null;
  } catch (error: any) {
    return null;
  }
};

export const apiOauth2Failure = async (): Promise<string | null> => {
  try {
    const response = await AxiosInstance.get<ApiResponse<string>>('/api/oauth2/failure');
    if (response.data.statusCode === 200) {
      return response.data.message;
    }
    return null;
  } catch (error: any) {
    toast.error(error.response?.data?.message || 'OAuth2 failure callback failed');
    return null;
  }
};

export const apiChangePassword = async (oldPassword: string, newPassword: string): Promise<boolean> => {
  try {
    const response = await AxiosInstance.post<ApiResponse<null>>('/api/change-password', { oldPassword, newPassword });
    if (response.data.statusCode === 200) {
      toast.success('Đổi mật khẩu thành công');
      return true;
    } else {
      toast.error(response.data.message);
      return false;
    }
  } catch (error: any) {
    toast.error(error.response?.data?.message || 'Đổi mật khẩu thất bại');
    return false;
  }
};
