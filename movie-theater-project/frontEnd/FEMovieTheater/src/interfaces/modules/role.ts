

export interface RoleResponse {
    name: string;
    description: string;
    permissions: string[];
    createdAt: string;
    updatedAt: string;
}

export interface RoleRequest {
    name: string;
    description: string;
    permissionNames: string[];
}
