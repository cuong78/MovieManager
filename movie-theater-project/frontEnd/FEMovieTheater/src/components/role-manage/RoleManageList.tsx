import React, { useEffect, useState } from "react";
import { useRole } from "../../hooks/index.ts";
import { usePermission } from "../../hooks/index.ts";
import { RoleRequest, RoleResponse } from "../../interfaces/index.ts";
import RoleTable from "./RoleTable.tsx";
import RoleFormModal from "./RoleFormModal.tsx";

const RoleManageList: React.FC = () => {
  const {
    roles,
    isLoading,
    total,
    fetchAllRoles,
    createRole,
    updateRole,
    deleteRole,
  } = useRole();
  const { permissions, fetchAllPermissions } = usePermission();

  const [page, setPage] = useState(1);
  const [searchKeyword, setSearchKeyword] = useState("");
  const [openModal, setOpenModal] = useState(false);
  const [editingRole, setEditingRole] = useState<RoleResponse | null>(null);

  useEffect(() => {
    fetchAllRoles(page - 1, 10);
    fetchAllPermissions(0, 100);
  }, [page]);

  const handleAdd = () => {
    setEditingRole(null);
    setOpenModal(true);
  };

  const handleEdit = (role: RoleResponse) => {
    setEditingRole(role);
    setOpenModal(true);
  };

  const handleDelete = async (role: RoleResponse) => {
    await deleteRole(role.name);
    fetchAllRoles(page - 1, 10);
  };

  const handleSave = async (values: RoleRequest, permissionNames: string[]) => {
    const data: RoleRequest = { ...values, permissionNames };
    if (editingRole) await updateRole(editingRole.name, data);
    else await createRole(data);
    setOpenModal(false);
    fetchAllRoles(page - 1, 10);
  };

  // filter on container
  const filteredRoles = roles.filter(
    (r) =>
      r.name.toLowerCase().includes(searchKeyword.toLowerCase()) ||
      r.description.toLowerCase().includes(searchKeyword.toLowerCase())
  );

  return (
    <>
      <RoleTable
        roles={filteredRoles}
        loading={isLoading}
        currentPage={page}
        total={total}
        searchKeyword={searchKeyword}
        onSearch={setSearchKeyword}
        onPageChange={setPage}
        onAdd={handleAdd}
        onEdit={handleEdit}
        onDelete={handleDelete}
      />

      <RoleFormModal
        visible={openModal}
        onCancel={() => setOpenModal(false)}
        onSave={handleSave}
        initialRole={editingRole}
        permissions={permissions.map((p) => p.name)}
      />
    </>
  );
};

export default RoleManageList;
