export interface EmployeeResponse {
    userId: string;
    fullName: string;
    identityCard: string;
    email: string;
    phoneNumber: string;
    address: string;
    status?: string;
    role?: string;
}

export interface EmployeeDetailResponse extends EmployeeResponse {
    username?: string;
    dateOfBirth?: string;
    gender?: string;
    status?: string;
    role?: string;
}

export interface AddEmployeeRequest {
    username: string;
    password: string;
    confirmPassword: string;
    fullName: string;
    email: string;
    phone: string;
    address: string;
    identityCard: string;
    dateOfBirth: string;
    gender: string;
}

export interface UpdateEmployeeRequest {
    password?: string;
    confirmPassword?: string;
    fullName: string;
    email: string;
    phone: string;
    address: string;
    identityCard: string;
    dateOfBirth: string;
    gender: string;
    status?: string;
    role?: string;
}

export interface ShiftAvailabilityRequest {
    workDate: string; // ISO date string
    availableShiftNumbers: number[];
}

export interface ShiftRegisterResult {
    shift: number;
    status: string;
    message: string;
}

export interface EmployeeScheduleResponse {
    scheduleId: number;
    shiftName: string;
    startTime: string; // ISO datetime string
    endTime: string;   // ISO datetime string
    workDate: string;  // ISO date string
    username: string;
    fullName: string;
}

export interface NextWeekScheduleResponse {
    scheduleId: number;
    shiftName: string;
    startTime: string; // ISO datetime string
    endTime: string;   // ISO datetime string
    workDate: string;  // ISO date string
    registeredEmployees: number;
    status: string;
    full: boolean;
}
