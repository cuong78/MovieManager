import React from 'react';
import AdminLayout from "../../../layouts/AdminLayout/AdminLayout";
import ProductPerformance from "../../../components/Analytics/ProductPerformance.tsx"

const ProductPerformancePage: React.FC = () => {
    return (
        <AdminLayout>
            <ProductPerformance/>
        </AdminLayout>
    );
};

export default ProductPerformancePage;
