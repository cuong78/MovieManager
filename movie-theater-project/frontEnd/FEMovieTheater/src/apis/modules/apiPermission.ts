import { PermissionRequest, PermissionResponse } from '../../interfaces/modules/permission.ts';
import { ApiService } from './apiService';
import { toast } from 'react-toastify';

const mainEndpoint = '/api/permissions';
const permissionApi = new ApiService<PermissionResponse, PermissionResponse, PermissionRequest, PermissionRequest>();

export const apiGetAllPermissions = async (page = 0, size = 10): Promise<{ content: PermissionResponse[]; totalElements: number; totalPages: number; }> => {
    const res = await permissionApi.customGet(`${mainEndpoint}?page=${page}&size=${size}`);
    if (res?.statusCode === 200) {
        return res.data;
    } else {
        toast.error(res?.message);
        return { content: [], totalElements: 0, totalPages: 0 };
    }
};

export const apiGetPermissionByName = async (name: string): Promise<PermissionResponse | null> => {
    const res = await permissionApi.customGet(`${mainEndpoint}/${name}`);
    if (res?.statusCode === 200) {
        return res.data;
    } else {
        toast.error(res?.message);
        return null;
    }
};

export const apiCreatePermission = async (data: PermissionRequest): Promise<PermissionResponse | null> => {
    const res = await permissionApi.customPost(mainEndpoint, data);
    if (res?.statusCode === 201) {
        toast.success(res.message);
        return res.data;
    } else {
        toast.error(res?.message);
        return null;
    }
};

export const apiUpdatePermission = async (name: string, data: PermissionRequest): Promise<PermissionResponse | null> => {
    const res = await permissionApi.customPut(`${mainEndpoint}/${name}`, data);
    if (res?.statusCode === 200) {
        toast.success(res.message);
        return res.data;
    } else {
        toast.error(res?.message);
        return null;
    }
}; 