import React, { useEffect } from "react";
import { Modal, Form, Input } from "antd";
import { PermissionRequest, PermissionResponse } from "../../interfaces/index";

type Props = {
  visible: boolean;
  onSave: (data: PermissionRequest) => void;
  onCancel: () => void;
  initialPermission: PermissionResponse | null;
};

const PermissionFormModal: React.FC<Props> = ({
  visible,
  onSave,
  onCancel,
  initialPermission,
}) => {
  const [form] = Form.useForm();

  useEffect(() => {
    if (initialPermission) {
      form.setFieldsValue(initialPermission);
    } else {
      form.resetFields();
    }
  }, [initialPermission]);

  const handleOk = async () => {
    const values = await form.validateFields();
    onSave(values);
  };

  return (
    <Modal
      title={initialPermission ? "Edit Permission" : "Add Permission"}
      open={visible}
      onOk={handleOk}
      onCancel={onCancel}
      okText="Save"
      cancelText="Cancel"
    >
      <Form form={form} layout="vertical">
        <Form.Item
          name="name"
          label="Permission Name"
          rules={[{ required: true, message: "Bắt buộc" }]}
        >
          <Input placeholder="VD: ROLE_ADMIN" />
        </Form.Item>
        <Form.Item
          name="description"
          label="Description"
          rules={[{ required: true, message: "Bắt buộc" }]}
        >
          <Input placeholder="About this permission" />
        </Form.Item>
      </Form>
    </Modal>
  );
};

export default PermissionFormModal;
