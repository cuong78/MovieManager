import { ApiResponse } from "../../interfaces/modules/apiResponse.ts";
import AxiosInstance from "../../utils/modules/axiosInstance.ts";

export class ApiService<T, A, C = any, U = any> {

    async getAll(page: string, size: string, customEndpoint: string): Promise<ApiResponse<T[]> | null> {
        return this.handleRequest(() =>
            AxiosInstance.get(`${customEndpoint}?page=${page}&size=${size}`)); // Lấy danh sách tất cả nè
    }

    async getById(id: string, customEndpoint: string): Promise<ApiResponse<A> | null> {
        return this.handleRequest(() => AxiosInstance.get(`${customEndpoint}/${id}`)); // Lấy theo id
    }

    async create(data: C, customEndpoint: string): Promise<ApiResponse<null> | null> {
        return this.handleRequest(() => AxiosInstance.post(customEndpoint, data)); // Tạo nè
    }

    async update(id: string, data: U, customEndpoint: string): Promise<ApiResponse<null> | null> {
        return this.handleRequest(() => AxiosInstance.put(`${customEndpoint}/${id}`, data));
    }

    async delete(id: string, customEndpoint: string): Promise<ApiResponse<null> | null> {
        return this.handleRequest(() =>
            AxiosInstance.delete(`${customEndpoint}/${id}`));
    }

    async search(keyword: string, page: string, size: string, customEndpoint: string): Promise<ApiResponse<T[]> | null> {
        return this.handleRequest(() =>
            AxiosInstance.get(`${customEndpoint}?keyword=${keyword}&page=${page}&size=${size}`));
    }

    async customGet(customEndpoint: string, params?: Record<string, any>): Promise<ApiResponse<any> | null> {
        return this.handleRequest(() =>
            AxiosInstance.get(customEndpoint, { params }));
    }

    async customPost(customEndpoint: string, data?: any): Promise<ApiResponse<any> | null> {
        return this.handleRequest(() =>
            AxiosInstance.post(customEndpoint, data));
    }

    async customExport(customEndpoint: string, data?: any,  config?: { responseType?: 'blob' }): Promise<Blob | null> {
        const response = await AxiosInstance.post(customEndpoint, data, config);
        try {
            return response.data as Blob;
        }catch {
            return null;
        }

    }

    async customPut(customEndpoint: string, data?: any): Promise<ApiResponse<any> | null> {
        return this.handleRequest(() =>
            AxiosInstance.put(customEndpoint, data));
    }

    async customDelete(customEndpoint: string): Promise<ApiResponse<any> | null> {
        return this.handleRequest(() =>
            AxiosInstance.delete(customEndpoint));
    }

    async customPatch(customEndpoint: string): Promise<ApiResponse<any> | null> {
        return this.handleRequest(() =>
            AxiosInstance.patch(customEndpoint));
    }

    private async handleRequest(
        requestFn: () => Promise<any>
    ): Promise<ApiResponse<any> | null> {
        try {
            const response = await requestFn();
            return response.data;
        } catch (err: any) {
            return {
                statusCode: err.response?.data?.statusCode,
                message: err.response?.data?.message || ["Có lỗi xảy ra!"],
                data: null,
            };
        }
    }
}