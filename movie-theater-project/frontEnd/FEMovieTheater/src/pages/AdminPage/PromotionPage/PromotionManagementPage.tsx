import AdminLayout from "../../../layouts/AdminLayout/AdminLayout.tsx";
import PromotionsManageList from "../../../components/promotion-manage/PromotionsManageList.tsx";

const PromotionManagementPage: React.FC = () => {
  return (
    <AdminLayout>
      <PromotionsManageList />
    </AdminLayout>
  );
};

export default PromotionManagementPage;
