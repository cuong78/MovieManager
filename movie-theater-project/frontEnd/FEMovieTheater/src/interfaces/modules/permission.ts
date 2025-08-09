export interface PermissionResponse {
    name: string;
    description?: string;
    createdAt: string;
    updatedAt: string;
}

export interface PermissionRequest {
    name: string;
    description?: string;
} 