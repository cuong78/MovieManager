import { useState } from 'react';
import {
    apiCreateEmployee,
    apiDeleteEmployee,
    apiGetAllEmployees,
    apiGetEmployeeById,
    apiUpdateEmployee
} from '../../apis';
import {
    AddEmployeeRequest,
    EmployeeDetailResponse,
    EmployeeResponse,
    UpdateEmployeeRequest
} from '../../interfaces';
import {
    apiAutoGenerateWeeklySchedule,
    apiRegisterAvailability,
    apiGetUserSchedule,
    apiGetAllSchedules,
    apiTestEmailWarning,
    apiGetMySchedule,
    apiGetSalaryByMonth
} from '../../apis';

import { ShiftAvailabilityRequest, ShiftRegisterResult, EmployeeScheduleResponse } from '../../interfaces/modules/employee.ts';

export const useEmployeeList = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [employees, setEmployees] = useState<EmployeeResponse[]>([]);

    const fetchAllEmployees = async (page: number) => {
        try {
            setIsLoading(true);
            const response = await apiGetAllEmployees(page, 10); // Increased page size to 100 to show more employees
            if (response) {
                setEmployees(response);
            }
        } finally {
            setIsLoading(false);
        }
    };

    return {
        isLoading,
        employees,
        fetchAllEmployees
    };
};

export const useEmployeeCRUD = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [employeeDetail, setEmployeeDetail] = useState<EmployeeDetailResponse | null>(null);

    const fetchEmployeeDetail = async (employee_id: string) => {
        try {
            setIsLoading(true);
            const response = await apiGetEmployeeById(employee_id);
            if (response) {
                setEmployeeDetail(response);
            }
        } finally {
            setIsLoading(false);
        }
    };

    const fetchCreateEmployee = async (data: AddEmployeeRequest) => {
        try {
            setIsLoading(true);
            await apiCreateEmployee(data);
        } finally {
            setIsLoading(false);
        }
    };

    const fetchUpdateEmployee = async (employee_id: string, data: UpdateEmployeeRequest) => {
        try {
            setIsLoading(true);
            await apiUpdateEmployee(employee_id, data);
        } finally {
            setIsLoading(false);
        }
    };

    const fetchDeleteEmployee = async (employee_id: string) => {
        try {
            setIsLoading(true);
            await apiDeleteEmployee(employee_id);
        } finally {
            setIsLoading(false);
        }
    };

    return {
        isLoading,
        employeeDetail,
        fetchEmployeeDetail,
        fetchCreateEmployee,
        fetchUpdateEmployee,
        fetchDeleteEmployee
    };
};

export const useAutoGenerateWeeklySchedule = () => {
    const [loading, setLoading] = useState(false);
    const [success, setSuccess] = useState<boolean | null>(null);

    const generate = async () => {
        setLoading(true);
        const result = await apiAutoGenerateWeeklySchedule();
        setSuccess(result);
        setLoading(false);
        return result;
    };

    return { generate, loading, success };
};

export const useRegisterAvailability = () => {
    const [loading, setLoading] = useState(false);
    const [result, setResult] = useState<boolean>(false);

    const register = async (data: ShiftAvailabilityRequest) => {
        setLoading(true);
        const res = await apiRegisterAvailability(data);
        setResult(res);
        setLoading(false);
        return res;
    };

    return { register, loading, result };
};

export const useUserSchedule = () => {
    const [loading, setLoading] = useState(false);
    const [schedules, setSchedules] = useState<EmployeeScheduleResponse[] | null>(null);

    const fetch = async (start: string, end: string) => {
        setLoading(true);
        const res = await apiGetUserSchedule(start, end);
        setSchedules(res);
        setLoading(false);
        return res;
    };

    return { fetch, loading, schedules };
};

export const useAllSchedules = () => {
    const [loading, setLoading] = useState(false);
    const [schedules, setSchedules] = useState<EmployeeScheduleResponse[] | null>(null);

    const fetch = async (start: string, end: string) => {
        setLoading(true);
        const res = await apiGetAllSchedules(start, end);
        setSchedules(res);
        setLoading(false);
        return res;
    };

    return { fetch, loading, schedules };
};

export const useTestEmailWarning = () => {
    const [loading, setLoading] = useState(false);
    const [success, setSuccess] = useState<boolean | null>(null);

    const test = async () => {
        setLoading(true);
        const res = await apiTestEmailWarning();
        setSuccess(res);
        setLoading(false);
        return res;
    };

    return { test, loading, success };
};

export const useMySchedule = () => {
    const [loading, setLoading] = useState(false);
    const [schedules, setSchedules] = useState<EmployeeScheduleResponse[] | null>(null);

    const fetch = async (start: string, end: string) => {
        setLoading(true);
        const res = await apiGetMySchedule(start, end);
        setSchedules(res);
        setLoading(false);
        return res;
    };

    return { fetch, loading, schedules };
};

export const useSalaryByMonth = () => {
  const [loading, setLoading] = useState(false);
  const [salaryList, setSalaryList] = useState<any[] | null>(null);

  const fetch = async (year: number, month: number) => {
    setLoading(true);
    const res = await apiGetSalaryByMonth(year, month);
    setSalaryList(res);
    setLoading(false);
    return res;
  };

  return { loading, salaryList, fetch };
};
