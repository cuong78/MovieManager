import React from "react";
import AdminLayout from "../../../layouts/AdminLayout/AdminLayout.tsx";
import CouponManageList from "../../../components/coupon-manage/CouponManageList.tsx";

const CouponManagementPage: React.FC = () => {
  return <AdminLayout children={<CouponManageList />} />;
};

export default CouponManagementPage;
