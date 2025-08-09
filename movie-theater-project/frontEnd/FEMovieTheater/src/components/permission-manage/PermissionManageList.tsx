import React, { useEffect, useState } from "react";
import { usePermission } from "../../hooks/index.ts";
import {
  PermissionRequest,
  PermissionResponse,
} from "../../interfaces/index.ts";
import PermissionTable from "./PermissionTable.tsx";
import PermissionFormModal from "./PermissionFormModal.tsx";

const PermissionManageList: React.FC = () => {
  const {
    permissions,
    isLoading,
    total,
    fetchAllPermissions,
    createPermission,
    updatePermission,
  } = usePermission();

  const [page, setPage] = useState(1);
  const [searchKeyword, setSearchKeyword] = useState("");
  const [openModal, setOpenModal] = useState(false);
  const [editingPermission, setEditingPermission] =
    useState<PermissionResponse | null>(null);

  useEffect(() => {
    fetchAllPermissions(page - 1, 10);
  }, [page]);

  const handleAdd = () => {
    setEditingPermission(null);
    setOpenModal(true);
  };

  const handleEdit = (permission: PermissionResponse) => {
    setEditingPermission(permission);
    setOpenModal(true);
  };

  const handleSave = async (values: PermissionRequest) => {
    if (editingPermission) {
      await updatePermission(editingPermission.name, values);
    } else {
      await createPermission(values);
    }
    setOpenModal(false);
    fetchAllPermissions(page - 1, 10);
  };

  const filteredPermissions = permissions.filter(
    (p) =>
      p.name.toLowerCase().includes(searchKeyword.toLowerCase()) ||
      (p.description &&
        p.description.toLowerCase().includes(searchKeyword.toLowerCase()))
  );

  return (
    <>
      <PermissionTable
        permissions={filteredPermissions}
        loading={isLoading}
        currentPage={page}
        total={total}
        onSearch={setSearchKeyword}
        searchKeyword={searchKeyword}
        onPageChange={setPage}
        onAdd={handleAdd}
        onEdit={handleEdit}
      />

      <PermissionFormModal
        visible={openModal}
        onCancel={() => setOpenModal(false)}
        onSave={handleSave}
        initialPermission={editingPermission}
      />
    </>
  );
};

export default PermissionManageList;
