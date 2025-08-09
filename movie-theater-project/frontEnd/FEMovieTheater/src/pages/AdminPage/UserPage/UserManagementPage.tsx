import React from "react";
import AdminLayout from "../../../layouts/AdminLayout/AdminLayout.tsx";
import UserManageList from "../../../components/user-manage/UserManageList.tsx";

const UserManagementPage: React.FC = () => {
  return (
    <AdminLayout>
      <UserManageList />
    </AdminLayout>
  );
};

export default UserManagementPage;
