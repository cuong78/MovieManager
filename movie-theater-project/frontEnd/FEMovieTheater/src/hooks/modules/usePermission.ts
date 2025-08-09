import { useState } from 'react';
import { PermissionRequest, PermissionResponse } from '../../interfaces/modules/permission.ts';
import { apiGetAllPermissions, apiGetPermissionByName, apiCreatePermission, apiUpdatePermission } from '../../apis/modules/apiPermission.ts';

export const usePermission = () => {
    const [permissions, setPermissions] = useState<PermissionResponse[]>([]);
    const [isLoading, setIsLoading] = useState(false);
    const [total, setTotal] = useState(0);
    const [totalPages, setTotalPages] = useState(0);

    const fetchAllPermissions = async (page = 0, size = 10) => {
        setIsLoading(true);
        const res = await apiGetAllPermissions(page, size);
        setPermissions(res.content);
        setTotal(res.totalElements);
        setTotalPages(res.totalPages);
        setIsLoading(false);
    };

    const fetchPermissionByName = async (name: string) => {
        setIsLoading(true);
        const res = await apiGetPermissionByName(name);
        setIsLoading(false);
        return res;
    };

    const createPermission = async (data: PermissionRequest) => {
        setIsLoading(true);
        const res = await apiCreatePermission(data);
        setIsLoading(false);
        return res;
    };

    const updatePermission = async (name: string, data: PermissionRequest) => {
        setIsLoading(true);
        const res = await apiUpdatePermission(name, data);
        setIsLoading(false);
        return res;
    };

    return {
        permissions,
        isLoading,
        total,
        totalPages,
        fetchAllPermissions,
        fetchPermissionByName,
        createPermission,
        updatePermission,
    };
}; 