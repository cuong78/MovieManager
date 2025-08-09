import { useState } from "react";
import { apiGetDashboardStats, apiGetDashboardRevenue } from "../../apis/modules/apiDashboard.ts";
import { DashboardRequest, DashboardResponse, RevenueReportResponse } from "../../interfaces/modules/dashboard.ts";

export const useDashboardStats = () => {
    const [data, setData] = useState<DashboardResponse | null>(null);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);

    const fetchStats = async (request: DashboardRequest) => {
        setLoading(true);
        setError(null);
        try {
            const res = await apiGetDashboardStats(request);
            setData(res);
        } catch (e: any) {
            setError(e.message || "Error fetching dashboard stats");
        } finally {
            setLoading(false);
        }
    };

    return { data, loading, error, fetchStats };
};

export const useDashboardRevenue = () => {
    const [data, setData] = useState<RevenueReportResponse | null>(null);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);

    const fetchRevenue = async (request: DashboardRequest) => {
        setLoading(true);
        setError(null);
        try {
            const res = await apiGetDashboardRevenue(request);
            setData(res);
        } catch (e: any) {
            setError(e.message || "Error fetching dashboard revenue");
        } finally {
            setLoading(false);
        }
    };

    return { data, loading, error, fetchRevenue };
}; 