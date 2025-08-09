import AdminLayout from "../../layouts/AdminLayout/AdminLayout";
import React from "react";
import { useParams } from "react-router-dom";
import FeedbackDetailList from "../../components/Admin/Feedback/FeedbackDetailList";

const FeedbackDetailPage: React.FC = () => {
    const { movieId } = useParams<{ movieId: string }>();
    return (
        <AdminLayout>
            <FeedbackDetailList movieId={movieId ? Number(movieId) : undefined} />
        </AdminLayout>
    );
};

export default FeedbackDetailPage; 