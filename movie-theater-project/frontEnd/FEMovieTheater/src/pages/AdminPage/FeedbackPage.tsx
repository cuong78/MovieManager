import AdminLayout from "../../layouts/AdminLayout/AdminLayout";
import FeedbackManageList from "../../components/Admin/Feedback/FeedbackManageList";
import React from "react";

const FeedbackPage: React.FC = () => {
    return (
        <AdminLayout>
            <FeedbackManageList />
        </AdminLayout>
    );
};

export default FeedbackPage; 