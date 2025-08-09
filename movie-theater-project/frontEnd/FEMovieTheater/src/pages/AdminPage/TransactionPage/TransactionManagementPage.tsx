import React from "react";
import TransactionManageList from "../../../components/transaction-manage/TransactionManageList";
import AdminLayout from "../../../layouts/AdminLayout/AdminLayout";

const TransactionManagementPage: React.FC = () => {
  return <AdminLayout children={<TransactionManageList />} />;
};

export default TransactionManagementPage;
