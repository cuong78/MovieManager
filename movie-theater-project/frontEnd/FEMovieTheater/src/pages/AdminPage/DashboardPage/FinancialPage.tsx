import React from 'react';
import AdminLayout from "../../../layouts/AdminLayout/AdminLayout";
import FinancialSummaryModule from "../../../components/FinancialSummary/FinancialSummaryModule.tsx";

const FinancialPage: React.FC = () => {
    return (
        <AdminLayout>
            <FinancialSummaryModule/>
        </AdminLayout>
    );
};

export default FinancialPage;
