import React from 'react';
import AdminLayout from "../../../layouts/AdminLayout/AdminLayout";
import LoyaltyModule from "../../../components/Loyalty/LoyaltyModule.tsx";

const LoyaltyPage: React.FC = () => {
    return (
        <AdminLayout>
            <LoyaltyModule/>
        </AdminLayout>
    );
};

export default LoyaltyPage;
