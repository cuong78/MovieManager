import React, { useEffect, useState } from "react";
import { Modal, Form, Input, Select } from "antd";
import { RoleRequest, RoleResponse } from "../../interfaces/index";

type RoleFormModalProps = {
  visible: boolean;
  onSave: (values: RoleRequest, permissionNames: string[]) => void;
  onCancel: () => void;
  initialRole: RoleResponse | null;
  permissions: string[];
};

const RoleFormModal: React.FC<RoleFormModalProps> = ({
  visible,
  onSave,
  onCancel,
  initialRole,
  permissions,
}) => {
  const [form] = Form.useForm();
  const [selectedPermissions, setSelectedPermissions] = useState<string[]>([]);

  useEffect(() => {
    if (initialRole) {
      form.setFieldsValue({
        name: initialRole.name,
        description: initialRole.description,
        permissionNames: initialRole.permissions,
      });
      setSelectedPermissions(initialRole.permissions);
    } else {
      form.resetFields();
      setSelectedPermissions([]);
    }
  }, [initialRole, form]);

  const handleOk = async () => {
    const values = (await form.validateFields()) as RoleRequest;
    onSave(values, selectedPermissions);
  };

  return (
    <Modal
      title={initialRole ? "Edit Role" : "Add Role"}
      open={visible}
      onOk={handleOk}
      onCancel={onCancel}
      okText="Save"
      cancelText="Cancel"
    >
      <Form form={form} layout="vertical">
        <Form.Item
          name="name"
          label="Role Name"
          rules={[{ required: true, message: "Bắt buộc" }]}
        >
          {/* <Input disabled={!!initialRole} /> */}
          <Input />
        </Form.Item>

        <Form.Item
          name="description"
          label="Description"
          rules={[{ required: true, message: "Bắt buộc" }]}
        >
          <Input />
        </Form.Item>

        <Form.Item
          name="permissionNames"
          label="Permissions"
          rules={[{ required: true, message: "Bắt buộc" }]}
        >
          <Select
            mode="multiple"
            placeholder="Choose Role Permissions"
            options={permissions.map((p) => ({ label: p, value: p }))}
            value={selectedPermissions}
            onChange={setSelectedPermissions}
            style={{ width: "100%" }}
          />
        </Form.Item>
      </Form>
    </Modal>
  );
};

export default RoleFormModal;
