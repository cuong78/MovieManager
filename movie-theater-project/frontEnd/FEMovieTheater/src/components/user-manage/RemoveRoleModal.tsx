import React from "react";
import { Modal, Select } from "antd";

interface Props {
  visible: boolean;
  availableRoles: string[];
  selectedRole: string | null;
  onChange: (role: string) => void;
  onConfirm: () => void;
  onCancel: () => void;
}

const RemoveRoleModal: React.FC<Props> = ({
  visible,
  availableRoles,
  selectedRole,
  onChange,
  onConfirm,
  onCancel,
}) => (
  <Modal
    title="Xóa Role khỏi User"
    visible={visible}
    onOk={onConfirm}
    onCancel={onCancel}
    okText="Xóa"
    cancelText="Hủy"
  >
    <Select
      style={{ width: "100%" }}
      placeholder="Chọn role để xóa"
      value={selectedRole || undefined}
      onChange={onChange}
    >
      {availableRoles.map((r) => (
        <Select.Option key={r} value={r}>
          {r}
        </Select.Option>
      ))}
    </Select>
  </Modal>
);

export default RemoveRoleModal;
