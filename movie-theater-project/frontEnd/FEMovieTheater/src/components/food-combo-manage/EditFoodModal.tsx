import React, { useEffect, useState } from "react";
import { Modal, Form, Input, InputNumber, Spin } from "antd";
import { FoodItemUpdateRequest } from "../../interfaces/index.ts";
import { apiGetFoodById, apiUpdateFood } from "../../apis/index.ts";

interface EditFoodModalProps {
  visible: boolean;
  foodId: string;
  onClose: () => void;
}

const EditFoodModal: React.FC<EditFoodModalProps> = ({
  visible,
  foodId,
  onClose,
}) => {
  const [form] = Form.useForm<FoodItemUpdateRequest>();
  const [initialLoading, setInitialLoading] = useState(true);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (visible) {
      setInitialLoading(true);
      apiGetFoodById(foodId)
        .then((food) => {
          if (food) {
            form.setFieldsValue({
              name: food.name,
              price: food.price,
              purchasePrice: food.purchasePrice ?? 0,
              quantityToAdd: food.quantityAvailable,
              imageUrl: food.imageUrl || "",
            });
          } else {
            onClose();
          }
        })
        .catch(() => {
          onClose();
        })
        .finally(() => setInitialLoading(false));
    }
  }, [visible]);

  const handleOk = async () => {
    try {
      const values = await form.validateFields();
      setSaving(true);
      await apiUpdateFood(foodId, values);
      onClose();
    } catch {
    } finally {
      setSaving(false);
    }
  };

  return (
    <Modal
      visible={visible}
      title="Chỉnh sửa Món Ăn"
      onCancel={() => {
        form.resetFields();
        onClose();
      }}
      onOk={handleOk}
      confirmLoading={saving}
      okText="Lưu"
      cancelText="Hủy"
      destroyOnClose
      width={600}
    >
      {initialLoading ? (
        <div style={{ textAlign: "center", padding: 24 }}>
          <Spin size="large" />
        </div>
      ) : (
        <Form form={form} layout="vertical">
          <Form.Item
            name="name"
            label="Tên món ăn"
            rules={[
              { required: true, message: "Vui lòng nhập tên!" },
              { min: 2, message: "Ít nhất 2 ký tự!" },
            ]}
          >
            <Input />
          </Form.Item>

          <Form.Item
            name="price"
            label="Giá bán (VNĐ)"
            rules={[
              { required: true, message: "Nhập giá bán!" },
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
              { required: true, message: "Nhập giá nhập!" },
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
            name="quantityToAdd"
            label="Số lượng"
            rules={[
              { required: true, message: "Nhập số lượng!" },
              { type: "number", min: 0, message: "Phải ≥ 0!" },
            ]}
          >
            <InputNumber style={{ width: "100%" }} min={0} />
          </Form.Item>

          <Form.Item name="imageUrl" label="URL hình ảnh">
            <Input />
          </Form.Item>
        </Form>
      )}
    </Modal>
  );
};

export default EditFoodModal;
