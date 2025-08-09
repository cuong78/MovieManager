import React from "react";
import AdminLayout from "../../../layouts/AdminLayout/AdminLayout.tsx";
import UnifiedShowtimeManagement from "../../../components/showtime-manage/UnifiedShowtimeManagement.tsx";

const ShowtimeManagementPage: React.FC = () => {
  return (
    <AdminLayout>
      <UnifiedShowtimeManagement />
    </AdminLayout>
  );
};

export default ShowtimeManagementPage;
