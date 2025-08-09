import React from "react";
import PermissionManageList from "../../../components/permission-manage/PermissionManageList";
import AdminLayout from "../../../layouts/AdminLayout/AdminLayout.tsx";

const PermissionManagementPage: React.FC = () => {
  return <AdminLayout children={<PermissionManageList />} />;
};

export default PermissionManagementPage;
