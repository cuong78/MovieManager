import React from "react";
import { Modal } from "antd";

type Props = { visible: boolean; onConfirm: () => void; onCancel: () => void };

const EmployeeDeleteModal: React.FC<Props> = ({
  visible,
  onConfirm,
  onCancel,
}) => (
  <Modal
    title="Confirm Delete"
    visible={visible}
    onOk={onConfirm}
    onCancel={onCancel}
    okButtonProps={{ danger: true }}
  >
    <p>
      Are you sure you want to delete this employee? This action cannot be
      undone.
    </p>
  </Modal>
);

export default EmployeeDeleteModal;
