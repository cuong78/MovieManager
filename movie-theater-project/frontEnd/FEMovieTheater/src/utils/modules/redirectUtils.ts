/**
 * Utility functions for handling redirect after login
 */

/**
 * Lưu trữ endpoint hiện tại để khôi phục sau khi đăng nhập
 * @param path - Đường dẫn hiện tại (bao gồm cả query params)
 */
export const saveRedirectPath = (path: string): void => {
    localStorage.setItem('redirectAfterLogin', path);
};

/**
 * Lấy endpoint đã lưu trữ
 * @returns Đường dẫn đã lưu trữ hoặc null nếu không có
 */
export const getRedirectPath = (): string | null => {
    return localStorage.getItem('redirectAfterLogin');
};

/**
 * Xóa endpoint đã lưu trữ
 */
export const clearRedirectPath = (): void => {
    localStorage.removeItem('redirectAfterLogin');
};

/**
 * Kiểm tra xem có endpoint đã lưu trữ không
 * @returns true nếu có endpoint đã lưu trữ
 */
export const hasRedirectPath = (): boolean => {
    return localStorage.getItem('redirectAfterLogin') !== null;
};

/**
 * Lưu trữ endpoint hiện tại từ window.location
 */
export const saveCurrentPath = (): void => {
    const currentPath = window.location.pathname + window.location.search;
    saveRedirectPath(currentPath);
}; 