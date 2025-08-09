import React from "react";
import RoleManageList from "../../../components/role-manage/RoleManageList.tsx";
import AdminLayout from "../../../layouts/AdminLayout/AdminLayout.tsx";

const RoleManagementPage: React.FC = () => {
  return <AdminLayout children={<RoleManageList />} />;
};

export default RoleManagementPage;
