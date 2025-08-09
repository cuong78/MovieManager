import React from 'react';
import AdminLayout from "../../../layouts/AdminLayout/AdminLayout";
import AnalyticsModule from "../../../components/Analytics/AnalyticsModule.tsx";

const AnalyticsPage: React.FC = () => {
    return (
        <AdminLayout>
            <AnalyticsModule/>
        </AdminLayout>
    );
};

export default AnalyticsPage;
