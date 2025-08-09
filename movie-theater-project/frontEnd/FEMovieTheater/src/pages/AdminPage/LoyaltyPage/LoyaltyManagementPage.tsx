import AdminLayout from "../../../layouts/AdminLayout/AdminLayout";
import LoyaltyManageList from "../../../components/loyalty-manage/LoyaltyManageList";

const LoyaltyManagementPage: React.FC = () => {
  return (
    <AdminLayout>
      <LoyaltyManageList />
    </AdminLayout>
  );
};

export default LoyaltyManagementPage;
