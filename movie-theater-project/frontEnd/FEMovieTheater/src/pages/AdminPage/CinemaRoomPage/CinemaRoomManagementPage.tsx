import React from "react";
import AdminLayout from "../../../layouts/AdminLayout/AdminLayout.tsx";
import CinemaRoomManageList from "../../../components/room-manage/CinemaRoomManageList.tsx";

const CinemaRoomManagementPage: React.FC = () => {
  return (
    <AdminLayout>
      <CinemaRoomManageList />
    </AdminLayout>
  );
};

export default CinemaRoomManagementPage;
