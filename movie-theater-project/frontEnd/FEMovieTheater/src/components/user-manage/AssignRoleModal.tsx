import React from "react";
import { Modal, Select } from "antd";
import { RoleResponse } from "../../interfaces/index";

interface Props {
  visible: boolean;
  roles: RoleResponse[];
  selectedRole: string | null;
  onChange: (role: string) => void;
  onConfirm: () => void;
  onCancel: () => void;
}

const AssignRoleModal: React.FC<Props> = ({
  visible,
  roles,
  selectedRole,
  onChange,
  onConfirm,
  onCancel,
}) => (
  <Modal
    title="Gán Role cho User"
    visible={visible}
    onOk={onConfirm}
    onCancel={onCancel}
    okText="Gán"
    cancelText="Hủy"
  >
    <Select
      style={{ width: "100%" }}
      placeholder="Chọn role"
      value={selectedRole || undefined}
      onChange={onChange}
    >
      {roles.map((r) => (
        <Select.Option key={r.name} value={r.name}>
          {r.name}
        </Select.Option>
      ))}
    </Select>
  </Modal>
);

export default AssignRoleModal;
