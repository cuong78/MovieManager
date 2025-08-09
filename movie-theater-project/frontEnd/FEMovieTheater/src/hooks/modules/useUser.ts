import { useState } from 'react';
import {
    UserInfoResponse,
    UserResponse,
    UserUpdateInfoRequest,
    CustomerFilterRequest,
    FilterResponse,
    CustomerDetailedResponse,
    FilterDetailedResponse
} from '../../interfaces/modules/user.ts';
import {
    apiGetAllUsers,
    apiGetUserPageCount,
    apiGetUserInfoByPhone,
    apiGetUserProfile,
    apiUpdateUserProfile,
    apiFilterCustomers,
    apiExportCustomersToCSV
} from '../../apis/modules/apiUser.ts';

export const useUserList = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [users, setUsers] = useState<UserResponse[]>([]);
    const [totalPages, setTotalPages] = useState(0);

    const fetchAllUsers = async (page: number, size: number = 10) => {
        try {
            setIsLoading(true);
            const response = await apiGetAllUsers(page, size);
            if (response) setUsers(response);

            const pageCount = await apiGetUserPageCount(size);
            if (pageCount !== null) setTotalPages(pageCount);
        } finally {
            setIsLoading(false);
        }
    };

    return {
        isLoading,
        users,
        totalPages,
        fetchAllUsers
    };
};

export const useUserDetail = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [userDetail, setUserDetail] = useState<UserInfoResponse>();
    const [userProfile, setUserProfile] = useState<UserResponse>();

    const fetchUserInfoByPhone = async (phone: string) => {
        try {
            setIsLoading(true);
            const response = await apiGetUserInfoByPhone(phone);
            if (response) setUserDetail(response);
        } finally {
            setIsLoading(false);
        }
    };

    const fetchUserInfo = async () => {
        try {
            setIsLoading(true);
            const response = await apiGetUserProfile();
            if (response) setUserProfile(response);
        } finally {
            setIsLoading(false);
        }
    };

    const updateUserProfile = async (data: UserUpdateInfoRequest) => {
        try {
            setIsLoading(true);
            await apiUpdateUserProfile(data);
        } finally {
            setIsLoading(false);
        }
    };

    return {
        isLoading,
        userDetail,
        userProfile,
        fetchUserInfoByPhone,
        fetchUserInfo,
        updateUserProfile
    };
};

export const useFilterCustomers = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [filteredCustomers, setFilteredCustomers] = useState<FilterDetailedResponse | null>(null);
    const [error, setError] = useState<string | null>(null);

    const fetchFilteredCustomers = async (request: CustomerFilterRequest) => {
        setIsLoading(true);
        setError(null);
        try {
            const response = await apiFilterCustomers(request);
            setFilteredCustomers(response);
            return response;
        } catch (e: any) {
            setError(e.message || 'Lỗi khi filter customers');
            return null;
        } finally {
            setIsLoading(false);
        }
    };

    return {
        isLoading,
        filteredCustomers,
        error,
        fetchFilteredCustomers
    };
};

export const useExportCustomers = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);

    const exportCustomersToCSV = async (request: CustomerFilterRequest) => {
        setIsLoading(true);
        setError(null);
        try {
            const response = await apiExportCustomersToCSV(request);
            const blob = new Blob([response.data], { type: 'text/csv' });

            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = 'customers.csv';
            document.body.appendChild(a);
            a.click();
            window.URL.revokeObjectURL(url);
            document.body.removeChild(a);

            return true;
        } catch (e: any) {
            setError(e.message || 'Lỗi khi export customers');
            return false;
        } finally {
            setIsLoading(false);
        }
    };

    return {
        isLoading,
        error,
        exportCustomersToCSV,
    };
};

// export const useUserCRUD = () => {
//     const [isLoading, setIsLoading] = useState(false);
//     const [userDetail, setUserDetail] = useState<UserResponse | null>(null);
//
//     const fetchUserDetail = async (userId: string) => {
//         try {
//             setIsLoading(true);
//             const response = await apiGetUserById(userId);
//             if (response) setUserDetail(response);
//         } finally {
//             setIsLoading(false);
//         }
//     };
//
//     const fetchUpdateUser = async (userId: string, data: UserUpdateRequest) => {
//         try {
//             setIsLoading(true);
//             await apiUpdateUser(userId, data);
//         } finally {
//             setIsLoading(false);
//         }
//     };
//
//     return {
//         isLoading,
//         userDetail,
//         fetchUserDetail,
//         fetchUpdateUser
//     };
// };
