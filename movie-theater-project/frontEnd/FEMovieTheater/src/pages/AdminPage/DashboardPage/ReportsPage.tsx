import React from 'react';
import AdminLayout from "../../../layouts/AdminLayout/AdminLayout";
import ReportsModule from "../../../components/Reports/ReportsModule.tsx";

const ReportsPage: React.FC = () => {
    return (
        <AdminLayout>
            <ReportsModule/>
        </AdminLayout>
    );
};

export default ReportsPage;
