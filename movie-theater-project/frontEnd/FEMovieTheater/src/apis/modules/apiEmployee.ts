import { ApiService } from "./apiService";
import {
    AddEmployeeRequest,
    EmployeeDetailResponse,
    EmployeeResponse,
    NextWeekScheduleResponse,
    UpdateEmployeeRequest
} from "../../interfaces/modules/employee.ts";
import { toast } from "react-toastify";
import { ShiftAvailabilityRequest, ShiftRegisterResult, EmployeeScheduleResponse } from '../../interfaces/modules/employee.ts';
import { ApiResponse } from '../../interfaces/modules/apiResponse.ts';
import axiosInstance from '../../utils/modules/axiosInstance.ts';

export const employeeApi = new ApiService<
    EmployeeResponse,
    EmployeeDetailResponse,
    AddEmployeeRequest,
    UpdateEmployeeRequest>();

const mainEndpoint = "/api/employees"

export const apiGetAllEmployees: (page: number, size: number) => Promise<EmployeeResponse[] | null | undefined>
    = async (page: number, size: number) => {
        const response = await employeeApi.getAll(page.toString(), size.toString(), mainEndpoint + "/getAll");
        if (response?.statusCode === 200) {
            // toast.success(response.message);
            return response.data;
        } else {
            toast.error(response?.message);
        }
    }

export const apiGetEmployeeById: (id: string) => Promise<EmployeeDetailResponse | null | undefined>
    = async (id: string) => {
        const response = await employeeApi.getById(id, mainEndpoint);
        if (response?.statusCode === 200) {
            // toast.success(response.message);
            return response.data;
        } else {
            toast.error(response?.message);
        }
    }

export const apiCreateEmployee: (data: AddEmployeeRequest) => Promise<void>
    = async (data: AddEmployeeRequest) => {
        const response = await employeeApi.create(data, mainEndpoint)
        if (response?.statusCode === 200) {
            toast.success(response.message);
        } else {
            toast.error(response?.message);
        }
    }

export const apiUpdateEmployee: (employee_id: string, data: UpdateEmployeeRequest) => Promise<void>
    = async (employee_id: string, data: UpdateEmployeeRequest) => {
        const response = await employeeApi.update(employee_id, data, mainEndpoint);
        if (response?.statusCode === 200) {
            toast.success(response.message);
        } else {
            toast.error(response?.message);
        }
    }

export const apiDeleteEmployee: (employee_id: string) => Promise<void>
    = async (employee_id: string) => {
        const response = await employeeApi.delete(employee_id, mainEndpoint);
        if (response?.statusCode === 200) {
            toast.success(response.message);
        } else {
            toast.error(response?.message);
        }
    }

// Tạo lịch tuần tự động (ADMIN)
export const apiAutoGenerateWeeklySchedule = async (): Promise<boolean> => {
    try {
        const res = await axiosInstance.post<ApiResponse<string>>('/api/employee-schedule/generate-weekly');
        return res.data.statusCode === 200;
    } catch (error: any) {
        return false;
    }
};

// Đăng ký ca làm (EMPLOYEE)
export const apiRegisterAvailability = async (data: ShiftAvailabilityRequest): Promise<boolean> => {
    try {
        const res: ShiftRegisterResult = await axiosInstance.post('/api/employee-schedule/register', data);
        if (res.status === "SUCCESS") return true;
        return false;
    } catch (error: any) {
        return false;
    }
};

// Lấy lịch làm việc của user (EMPLOYEE)
export const apiGetUserSchedule = async (start: string, end: string): Promise<EmployeeScheduleResponse[] | null> => {
    try {
        const res = await axiosInstance.get<ApiResponse<EmployeeScheduleResponse[]>>('/api/employee-schedule/getUserSchedule', {
            params: { start, end },
        });
        if (res.data.statusCode === 200) return res.data.data || [];
        return null;
    } catch (error: any) {
        return null;
    }
};

// Lấy lịch làm việc của user hiện tại (EMPLOYEE)
export const apiGetMySchedule = async (start: string, end: string): Promise<EmployeeScheduleResponse[] | null> => {
    try {
        const res = await axiosInstance.get<ApiResponse<EmployeeScheduleResponse[]>>('/api/employee-schedule/getUserSchedule', {
            params: { start, end },
        });
        if (res.data.statusCode === 200) return res.data.data || [];
        return null;
    } catch (error: any) {
        return null;
    }
};

// Lấy lịch làm việc tất cả nhân viên (ADMIN)
export const apiGetAllSchedules = async (start: string, end: string): Promise<EmployeeScheduleResponse[] | null> => {
    try {
        const res = await axiosInstance.get<ApiResponse<EmployeeScheduleResponse[]>>('/api/employee-schedule/allSchedules', {
            params: { start, end },
        });
        if (res.data.statusCode === 200) return res.data.data || [];
        return null;
    } catch (error: any) {
        return null;
    }
};

// Test gửi email cảnh báo (ADMIN)
export const apiTestEmailWarning = async (): Promise<boolean> => {
    try {
        const res = await axiosInstance.get<ApiResponse<string>>('/api/employee-schedule/test-email-warning');
        return res.data.statusCode === 200;
    } catch (error: any) {
        return false;
    }
};

// Lấy lương nhân viên theo tháng (ADMIN)
export const apiGetSalaryByMonth = async (year: number, month: number): Promise<any[] | null> => {
  try {
    const res = await axiosInstance.get<ApiResponse<any[]>>('/api/employee-schedule/salary', {
      params: { year, month },
    });
    if (res.data.statusCode === 200) return res.data.data || [];
    return null;
  } catch (error: any) {
    return null;
  }
};

// Lấy ca làm còn trống tuần sau (EMPLOYEE)
export const apiGetNextWeekAvailableShifts = async (): Promise<NextWeekScheduleResponse[] | null> => {
    try {
        const res = await axiosInstance.get<ApiResponse<NextWeekScheduleResponse[]>>('/api/employee-schedule/next-week');
        if (res.data.statusCode === 200) return res.data.data || [];
        return null;
    } catch (error: any) {
        return null;
    }
};