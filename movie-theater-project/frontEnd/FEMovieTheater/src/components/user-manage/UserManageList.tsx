import React, { useState, useEffect } from "react";
import { Form, Button } from "antd";
import { DownloadOutlined, FilterOutlined } from "@ant-design/icons";
import UserTable from "./UserTable";
import UserDetailModal from "./UserDetailModal";
import UserFilterForm from "./UserFilterForm";
import AssignRoleModal from "./AssignRoleModal";
import RemoveRoleModal from "./RemoveRoleModal";
import AdjustLoyaltyModal from "./AdjustLoyaltyModal";
import {
  useUserList,
  useFilterCustomers,
  useRole,
  useExportCustomers,
} from "../../hooks";
import {
  CustomerDetailedResponse,
  CustomerFilterRequest,
  UserResponse,
} from "../../interfaces/index";

const UserManageList: React.FC = () => {
  const [filterVisible, setFilterVisible] = useState(false);
  const [currentPage, setCurrentPage] = useState(1);
  const [filterForm] = Form.useForm();

  const {
    fetchAllUsers,
    users,
    totalPages,
    isLoading: loadingUsers,
  } = useUserList();
  const {
    fetchFilteredCustomers,
    filteredCustomers,
    isLoading: loadingFilter,
  } = useFilterCustomers();
  const { exportCustomersToCSV, isLoading: loadingExport } =
    useExportCustomers();
  const { roles, fetchAllRoles, assignRoleToUser, removeRoleFromUser } =
    useRole();

  const [detailUser, setDetailUser] = useState<
    UserResponse | CustomerDetailedResponse | null
  >(null);
  const [detailVisible, setDetailVisible] = useState(false);

  const [assignVisible, setAssignVisible] = useState(false);
  const [assignUserId, setAssignUserId] = useState<string | null>(null);
  const [selectedRole, setSelectedRole] = useState<string | null>(null);

  const [removeVisible, setRemoveVisible] = useState(false);
  const [removeUserId, setRemoveUserId] = useState<string | null>(null);
  const [removeRole, setRemoveRole] = useState<string | null>(null);

  const isFilterMode = !!filterVisible;

  useEffect(() => {
    fetchAllUsers(0);
  }, []);

  const handlePageChange = (page: any) => {
    setCurrentPage(page);
    if (isFilterMode) {
      const vals = filterForm.getFieldsValue();
      fetchFilteredCustomers({ ...vals, page: page - 1, size: 10 });
    } else {
      fetchAllUsers(page - 1);
    }
  };

  const handleFilter = (vals: CustomerFilterRequest) => {
    setCurrentPage(1);
    fetchFilteredCustomers({ ...vals, page: 0, size: 10 });
  };

  const handleReset = () => {
    filterForm.resetFields();
    setFilterVisible(false);
    fetchAllUsers(0);
  };

  const handleExport = async () => {
    await exportCustomersToCSV(filterForm.getFieldsValue());
  };

  const openDetail = (user: any) => {
    setDetailUser(user);
    setDetailVisible(true);
  };

  const openAssign = (userId: any) => {
    setAssignUserId(userId);
    setAssignVisible(true);
    fetchAllRoles();
  };
  const confirmAssign = async () => {
    if (assignUserId && selectedRole) {
      await assignRoleToUser(assignUserId, selectedRole);
      setAssignVisible(false);
    }
  };

  const openRemove = (userId: any) => {
    setRemoveUserId(userId);
    setRemoveVisible(true);
  };
  const confirmRemove = async () => {
    if (removeUserId && removeRole) {
      await removeRoleFromUser(removeUserId, removeRole);
      setRemoveVisible(false);
    }
  };

  const data =
    isFilterMode && filteredCustomers ? filteredCustomers.content : users;
  const total =
    isFilterMode && filteredCustomers
      ? filteredCustomers.totalPages * 10
      : totalPages * 10;

  const [adjustModalVisible, setAdjustModalVisible] = useState(false);
  const [adjustUserId, setAdjustUserId] = useState<string>("");

  const handleAdjustLoyalty = (userId: string) => {
    setAdjustUserId(userId);
    setAdjustModalVisible(true);
  };

  return (
    <>
      <div
        style={{
          marginBottom: 16,
          display: "flex",
          justifyContent: "end",
        }}
      >
        <div>
          <Button
            icon={<FilterOutlined />}
            onClick={() => setFilterVisible((v) => !v)}
          />
          <Button
            icon={<DownloadOutlined />}
            onClick={handleExport}
            loading={loadingExport}
            style={{ marginLeft: 8 }}
          />
        </div>
      </div>

      <UserFilterForm
        visible={filterVisible}
        form={filterForm}
        loading={loadingFilter}
        onSearch={handleFilter}
        onReset={handleReset}
      />

      <UserTable
        data={data}
        loading={loadingUsers || loadingFilter}
        currentPage={currentPage}
        total={total}
        isFilter={isFilterMode}
        filteredCustomers={filteredCustomers}
        onPageChange={handlePageChange}
        onViewDetail={openDetail}
        onAssignRole={openAssign}
        onRemoveRole={openRemove}
        onAdjustLoyalty={handleAdjustLoyalty}
      />
      {detailUser && (
        <UserDetailModal
          userDetail={detailUser}
          visible={detailVisible}
          onClose={() => setDetailVisible(false)}
        />
      )}

      <AssignRoleModal
        visible={assignVisible}
        roles={roles}
        selectedRole={selectedRole}
        onChange={setSelectedRole}
        onConfirm={confirmAssign}
        onCancel={() => setAssignVisible(false)}
      />

      <AdjustLoyaltyModal
        visible={adjustModalVisible}
        userId={adjustUserId}
        onClose={() => setAdjustModalVisible(false)}
        onAdjusted={() => {}}
      />

      <RemoveRoleModal
        visible={removeVisible}
        availableRoles={
          filteredCustomers?.content.find((u) => u.userId === removeUserId)
            ?.roles || []
        }
        selectedRole={removeRole}
        onChange={setRemoveRole}
        onConfirm={confirmRemove}
        onCancel={() => setRemoveVisible(false)}
      />
    </>
  );
};

export default UserManageList;
