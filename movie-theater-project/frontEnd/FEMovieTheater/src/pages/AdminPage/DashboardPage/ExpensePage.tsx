import React from 'react';
import AdminLayout from "../../../layouts/AdminLayout/AdminLayout";
import ExpenseModule from "../../../components/Expense/ExpenseModule.tsx";

const ExpensePage: React.FC = () => {
    return (
        <AdminLayout>
            <ExpenseModule/>
        </AdminLayout>
    );
};

export default ExpensePage;
