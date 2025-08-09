import React from 'react';
import AdminLayout from "../../../layouts/AdminLayout/AdminLayout";
import DashboardOverview from '../../../components/Dashboard/DashboardOverview';

const DashboardOverviewPage: React.FC = () => {
    return (
        <AdminLayout>
            <DashboardOverview />
        </AdminLayout>
    );
};

export default DashboardOverviewPage;
