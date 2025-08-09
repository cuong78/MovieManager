import { ApiService } from "./apiService";
import { UserInfoResponse, UserResponse, UserUpdateInfoRequest, CustomerFilterRequest, FilterResponse, CustomerDetailedResponse, FilterDetailedResponse } from "../../interfaces/modules/user.ts";
import { toast } from "react-toastify";
import AxiosInstance from "../../utils/modules/axiosInstance.ts";

export const userApi = new ApiService<
    UserResponse,
    UserResponse,
    null,
    UserUpdateInfoRequest>();

const mainEndpoint = "/api/users";

export const apiGetAllUsers: (page: number, size: number) => Promise<UserResponse[] | null | undefined>
    = async (page: number, size: number) => {
        const response = await userApi.getAll(page.toString(), size.toString(), mainEndpoint);
        if (response?.statusCode === 200) {
            return response.data;
        } else {
            toast.error(response?.message);
            return null;
        }
    }

// export const apiGetUserById: (id: string) => Promise<UserResponse | null | undefined>
//     = async (id: string) => {
//     const response = await userApi.getById(id, mainEndpoint);
//     if (response?.statusCode === 200) {
//         // toast.success(response.message);
//         return response.data;
//     } else {
//         toast.error(response?.message);
//         return null;
//     }
// }

// export const apiUpdateUser: (userId: string, data: UserUpdateRequest) => Promise<void>
//     = async (userId: string, data: UserUpdateRequest) => {
//     const response = await userApi.update(userId, data, mainEndpoint);
//     if (response?.statusCode === 200) {
//         toast.success(response.message);
//     } else {
//         toast.error(response?.message);
//     }
// }

export const apiGetUserPageCount: (size: number) => Promise<number | null>
    = async (size: number) => {
        const response = await userApi.customGet(`${mainEndpoint}/page-count`, { size });
        if (response?.statusCode === 200) {
            return response.data;
        } else {
            toast.error(response?.message);
            return null;
        }
    }

export const apiGetUserInfoByPhone: (phone: string) => Promise<UserInfoResponse | null>
    = async (phone: string) => {
        const response = await userApi.customGet(`${mainEndpoint}/getByPhone?`, { phone });
        if (response?.statusCode === 200) {
            return response.data;
        } else {
            toast.error(response?.message);
            return null;
        }
    }


export const apiGetUserProfile: () => Promise<UserResponse | null>
    = async () => {
        const response = await userApi.customGet(`${mainEndpoint}/profile`);
        if (response?.statusCode === 200) {
            // toast.success(response.message);
            return response.data;
        } else {
            toast.error(response?.message);
            return null;
        }
    }

export const apiUpdateUserProfile: (data: UserUpdateInfoRequest) => Promise<void>
    = async (data: UserUpdateInfoRequest) => {
        const response = await userApi.customPut(`${mainEndpoint}/profile`, data);
        if (response?.statusCode === 200) {
            toast.success(response.message);
        } else {
            toast.error(response?.message);
        }
    }

export const apiFilterCustomers = async (request: CustomerFilterRequest): Promise<FilterDetailedResponse | null> => {
    const response = await userApi.customPost(`${mainEndpoint}/filter`, request);
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
};


export const apiExportCustomersToCSV = (request: CustomerFilterRequest) =>
  AxiosInstance.post(`${mainEndpoint}/filter/export`, request, {
    responseType: 'blob',
  });

