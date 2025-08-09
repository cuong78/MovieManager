import React, { useState } from "react";
import { Modal, Form, Input, InputNumber } from "antd";
import { HandleFoodRequest } from "../../interfaces/index.ts";
import { apiCreateFood } from "../../apis/index.ts";

interface AddFoodModalProps {
  visible: boolean;
  onClose: () => void;
}

const AddFoodModal: React.FC<AddFoodModalProps> = ({ visible, onClose }) => {
  const [form] = Form.useForm<HandleFoodRequest>();
  const [loading, setLoading] = useState(false);

  const handleOk = async () => {
    try {
      const values = await form.validateFields();
      setLoading(true);
      const result = await apiCreateFood(values);
      if (result) {
        form.resetFields();
        onClose();
      }
    } catch {
    } finally {
      setLoading(false);
    }
  };

  return (
    <Modal
      visible={visible}
      title="Thêm Món Ăn Mới"
      onCancel={() => {
        form.resetFields();
        onClose();
      }}
      onOk={handleOk}
      confirmLoading={loading}
      okText="Thêm"
      cancelText="Hủy"
      destroyOnClose
      width={600}
    >
      <Form
        form={form}
        layout="vertical"
        initialValues={{
          name: "",
          price: 0,
          purchasePrice: 0,
          quantityAvailable: 0,
          imageUrl: "",
        }}
      >
        <Form.Item
          name="name"
          label="Tên món ăn"
          rules={[
            { required: true, message: "Vui lòng nhập tên món ăn!" },
            { min: 2, message: "Tên phải có ít nhất 2 ký tự!" },
          ]}
        >
          <Input placeholder="Nhập tên món ăn" />
        </Form.Item>

        <Form.Item
          name="price"
          label="Giá bán (VNĐ)"
          rules={[
            { required: true, message: "Vui lòng nhập giá bán!" },
            { type: "number", min: 0, message: "Phải ≥ 0!" },
          ]}
        >
          <InputNumber
            style={{ width: "100%" }}
            formatter={(v) => `${v}`.replace(/\B(?=(\d{3})+(?!\d))/g, ",")}
            parser={(v) => v!.replace(/[^\d]/g, "")}
          />
        </Form.Item>

        <Form.Item
          name="purchasePrice"
          label="Giá nhập (VNĐ)"
          rules={[
            { required: true, message: "Vui lòng nhập giá nhập!" },
            { type: "number", min: 0, message: "Phải ≥ 0!" },
          ]}
        >
          <InputNumber
            style={{ width: "100%" }}
            formatter={(v) => `${v}`.replace(/\B(?=(\d{3})+(?!\d))/g, ",")}
            parser={(v) => v!.replace(/[^\d]/g, "")}
          />
        </Form.Item>

        <Form.Item
          name="quantityAvailable"
          label="Số lượng có sẵn"
          rules={[
            { required: true, message: "Vui lòng nhập số lượng!" },
            { type: "number", min: 0, message: "Phải ≥ 0!" },
          ]}
        >
          <InputNumber style={{ width: "100%" }} min={0} />
        </Form.Item>

        <Form.Item name="imageUrl" label="URL hình ảnh">
          <Input placeholder="Nhập URL (tùy chọn)" />
        </Form.Item>
      </Form>
    </Modal>
  );
};

export default AddFoodModal;
