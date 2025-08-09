import { RoleRequest, RoleResponse } from '../../interfaces/modules/role.ts';
import { ApiService } from './apiService';
import { toast } from 'react-toastify';

const mainEndpoint = '/api/roles';
const roleApi = new ApiService<RoleResponse, RoleResponse, RoleRequest, RoleRequest>();

export const apiGetAllRoles = async (page = 0, size = 10): Promise<{ content: RoleResponse[]; totalElements: number; totalPages: number; }> => {
    const res = await roleApi.customGet(`${mainEndpoint}?page=${page}&size=${size}`);
    if (res?.statusCode === 200) {
        return res.data;
    } else {
        toast.error(res?.message);
        return { content: [], totalElements: 0, totalPages: 0 };
    }
};

export const apiGetRoleByName = async (name: string): Promise<RoleResponse | null> => {
    const res = await roleApi.customGet(`${mainEndpoint}/${name}`);
    if (res?.statusCode === 200) {
        return res.data;
    } else {
        toast.error(res?.message);
        return null;
    }
};

export const apiCreateRole = async (data: RoleRequest): Promise<RoleResponse | null> => {
    const res = await roleApi.customPost(mainEndpoint, data);
    if (res?.statusCode === 201) {
        toast.success(res.message);
        return res.data;
    } else {
        toast.error(res?.message);
        return null;
    }
};

export const apiUpdateRole = async (name: string, data: RoleRequest): Promise<RoleResponse | null> => {
    const res = await roleApi.customPut(`${mainEndpoint}/${name}`, data);
    if (res?.statusCode === 200) {
        toast.success(res.message);
        return res.data;
    } else {
        toast.error(res?.message);
        return null;
    }
};

export const apiDeleteRole = async (name: string): Promise<boolean> => {
    const res = await roleApi.customDelete(`${mainEndpoint}/${name}`);
    if (res?.statusCode === 200) {
        toast.success(res.message);
        return true;
    } else {
        toast.error(res?.message);
        return false;
    }
};

// Gán role cho user
export const apiAssignRoleToUser = async (userId: string, roleName: string): Promise<boolean> => {
    const res = await roleApi.customPost(`${mainEndpoint}/assign?userId=${userId}&roleName=${roleName}`);
    if (res?.statusCode === 200) {
        toast.success(res.message);
        return true;
    } else {
        toast.error(res?.message);
        return false;
    }
};

// Xóa role khỏi user
export const apiRemoveRoleFromUser = async (userId: string, roleName: string): Promise<boolean> => {
    const res = await roleApi.customPost(`${mainEndpoint}/remove?userId=${userId}&roleName=${roleName}`);
    if (res?.statusCode === 200) {
        toast.success(res.message);
        return true;
    } else {
        toast.error(res?.message);
        return false;
    }
};

// Thêm quyền cho role
export const apiAddPermissionsToRole = async (roleName: string, permissions: string[]): Promise<RoleResponse | null> => {
    const res = await roleApi.customPost(`${mainEndpoint}/${roleName}/permissions`, { permissions });
    if (res?.statusCode === 200) {
        toast.success(res.message);
        return res.data;
    } else {
        toast.error(res?.message);
        return null;
    }
};

// Xóa quyền khỏi role
export const apiRemovePermissionsFromRole = async (roleName: string, permissions: string[]): Promise<RoleResponse | null> => {
    // Dùng customPost để truyền body (BE nhận body PermissionsRequest)
    const res = await roleApi.customPost(`${mainEndpoint}/${roleName}/permissions/delete`, { permissions });
    if (res?.statusCode === 200) {
        toast.success(res.message);
        return res.data;
    } else {
        toast.error(res?.message);
        return null;
    }
};

// Các API phân quyền, gán role cho user, ... có thể bổ sung sau nếu cần 