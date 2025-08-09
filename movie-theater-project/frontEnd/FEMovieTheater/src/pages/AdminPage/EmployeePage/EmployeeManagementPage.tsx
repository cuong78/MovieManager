import AdminLayout from "../../../layouts/AdminLayout/AdminLayout.tsx";
import EmployeeManageList from "../../../components/employee-manage/EmployeeManageList.tsx";

const EmployeeManagementPage: React.FC = () => {
  return (
    <AdminLayout>
      <EmployeeManageList />
    </AdminLayout>
  );
};

export default EmployeeManagementPage;
