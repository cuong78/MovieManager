import AdminLayout from "../../../layouts/AdminLayout/AdminLayout";
import FoodAndComboManageList from "../../../components/food-combo-manage/FoodAndComboManageList";
import React from "react";

const FoodAndComboManagementPage: React.FC = () => {
  return (
    <AdminLayout>
      <FoodAndComboManageList />
    </AdminLayout>
  );
};

export default FoodAndComboManagementPage;
