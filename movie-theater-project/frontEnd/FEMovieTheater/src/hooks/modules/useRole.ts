import { useState } from 'react';
import { RoleRequest, RoleResponse } from '../../interfaces/modules/role.ts';
import { apiGetAllRoles, apiGetRoleByName, apiCreateRole, apiUpdateRole, apiDeleteRole, apiAssignRoleToUser, apiRemoveRoleFromUser, apiAddPermissionsToRole, apiRemovePermissionsFromRole } from '../../apis/modules/apiRole.ts';

export const useRole = () => {
    const [roles, setRoles] = useState<RoleResponse[]>([]);
    const [isLoading, setIsLoading] = useState(false);
    const [total, setTotal] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [error, setError] = useState<string | null>(null);

    const fetchAllRoles = async (page = 0, size = 10) => {
        setIsLoading(true);
        const res = await apiGetAllRoles(page, size);
        setRoles(res.content);
        setTotal(res.totalElements);
        setTotalPages(res.totalPages);
        setIsLoading(false);
    };

    const fetchRoleByName = async (name: string) => {
        setIsLoading(true);
        const res = await apiGetRoleByName(name);
        setIsLoading(false);
        return res;
    };

    const createRole = async (data: RoleRequest) => {
        setIsLoading(true);
        const res = await apiCreateRole(data);
        setIsLoading(false);
        return res;
    };

    const updateRole = async (name: string, data: RoleRequest) => {
        setIsLoading(true);
        const res = await apiUpdateRole(name, data);
        setIsLoading(false);
        return res;
    };

    const deleteRole = async (name: string) => {
        setIsLoading(true);
        const res = await apiDeleteRole(name);
        setIsLoading(false);
        return res;
    };

    // Gán role cho user
    const assignRoleToUser = async (userId: string, roleName: string) => {
        setIsLoading(true);
        setError(null);
        try {
            const res = await apiAssignRoleToUser(userId, roleName);
            return res;
        } catch (err: any) {
            setError(err?.message || 'Failed to assign role');
            return false;
        } finally {
            setIsLoading(false);
        }
    };

    // Xóa role khỏi user
    const removeRoleFromUser = async (userId: string, roleName: string) => {
        setIsLoading(true);
        setError(null);
        try {
            const res = await apiRemoveRoleFromUser(userId, roleName);
            return res;
        } catch (err: any) {
            setError(err?.message || 'Failed to remove role');
            return false;
        } finally {
            setIsLoading(false);
        }
    };

    // Thêm quyền cho role
    const addPermissionsToRole = async (roleName: string, permissions: string[]) => {
        setIsLoading(true);
        setError(null);
        try {
            const res = await apiAddPermissionsToRole(roleName, permissions);
            return res;
        } catch (err: any) {
            setError(err?.message || 'Failed to add permissions');
            return null;
        } finally {
            setIsLoading(false);
        }
    };

    // Xóa quyền khỏi role
    const removePermissionsFromRole = async (roleName: string, permissions: string[]) => {
        setIsLoading(true);
        setError(null);
        try {
            const res = await apiRemovePermissionsFromRole(roleName, permissions);
            return res;
        } catch (err: any) {
            setError(err?.message || 'Failed to remove permissions');
            return null;
        } finally {
            setIsLoading(false);
        }
    };

    return {
        roles,
        isLoading,
        error,
        total,
        totalPages,
        fetchAllRoles,
        fetchRoleByName,
        createRole,
        updateRole,
        deleteRole,
        assignRoleToUser,
        removeRoleFromUser,
        addPermissionsToRole,
        removePermissionsFromRole,
    };
}; 