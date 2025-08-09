import React, { useState, useEffect } from "react";
import {
  Modal,
  Form,
  Input,
  InputNumber,
  Button,
  Switch,
  Select,
  Space,
  Card,
  message,
  Spin,
} from "antd";
import { HandleComboRequest, FoodResponse } from "../../interfaces/index.ts";
import { apiCreateFoodCombo } from "../../apis/index.ts";
import { apiGetAllFood } from "../../apis/index.ts";

const { Option } = Select;

interface AddComboModalProps {
  visible: boolean;
  onClose: () => void;
}

interface SelectedFoodItem {
  foodItemId: number;
  quantity: number;
  name: string;
}

const AddComboModal: React.FC<AddComboModalProps> = ({ visible, onClose }) => {
  const [form] = Form.useForm<HandleComboRequest>();
  const [loading, setLoading] = useState(false);
  const [foods, setFoods] = useState<FoodResponse[]>([]);
  const [selectedFoods, setSelectedFoods] = useState<SelectedFoodItem[]>([]);
  const [loadingFoods, setLoadingFoods] = useState(true);

  useEffect(() => {
    apiGetAllFood()
      .then((data) => setFoods(data || []))
      .catch(() => message.error("Lỗi tải danh sách món ăn"))
      .finally(() => setLoadingFoods(false));
  }, []);

  const addItem = () =>
    setSelectedFoods((s) => [...s, { foodItemId: 0, quantity: 1, name: "" }]);
  const removeItem = (i: number) =>
    setSelectedFoods((s) => s.filter((_, idx) => idx !== i));
  const updateItem = (i: number, field: keyof SelectedFoodItem, val: any) => {
    setSelectedFoods((s) => {
      const copy = [...s];
      copy[i] = { ...copy[i], [field]: val };
      if (field === "foodItemId") {
        const f = foods.find((f) => f.foodItemId === val);
        copy[i].name = f?.name || "";
      }
      return copy;
    });
  };
  const totalPrice = () =>
    selectedFoods.reduce((sum, it) => {
      const f = foods.find((f) => f.foodItemId === it.foodItemId);
      return sum + (f?.price || 0) * it.quantity;
    }, 0);

  const handleOk = async () => {
    try {
      const vals = await form.validateFields();
      if (!selectedFoods.length) {
        message.error("Thêm ít nhất 1 món!");
        return;
      }
      if (selectedFoods.some((it) => it.foodItemId === 0 || it.quantity < 1)) {
        message.error("Kiểm tra lại món ăn trong combo!");
        return;
      }
      setLoading(true);
      const payload: HandleComboRequest = {
        ...vals,
        items: selectedFoods.map((it) => ({
          foodItemId: it.foodItemId,
          quantity: it.quantity,
        })),
      };
      await apiCreateFoodCombo(payload);
      message.success("Thêm combo thành công!");
      form.resetFields();
      setSelectedFoods([]);
      onClose();
    } catch {
      message.error("Thêm combo thất bại!");
    } finally {
      setLoading(false);
    }
  };

  return (
    <Modal
      visible={visible}
      title="Thêm Combo Mới"
      onCancel={onClose}
      onOk={handleOk}
      confirmLoading={loading}
      okText="Thêm"
      cancelText="Hủy"
      width={800}
      destroyOnClose
    >
      <Form
        form={form}
        layout="vertical"
        initialValues={{
          name: "",
          price: 0,
          limitedQuantity: false,
          quantityAvailable: 0,
          description: "",
          imageUrl: "",
        }}
      >
        <Form.Item
          name="name"
          label="Tên combo"
          rules={[
            { required: true, message: "Nhập tên combo!" },
            { min: 2, message: "Ít nhất 2 ký tự!" },
          ]}
        >
          <Input />
        </Form.Item>
        <Form.Item
          name="price"
          label="Giá combo (VNĐ)"
          rules={[
            { required: true, message: "Nhập giá combo!" },
            { type: "number", min: 0, message: "Phải ≥ 0!" },
          ]}
        >
          <InputNumber
            style={{ width: "100%" }}
            formatter={(v) => `${v}`.replace(/\B(?=(\d{3})+(?!\d))/g, ",")}
            parser={(v) => v!.replace(/[^\d]/g, "")}
          />
        </Form.Item>
        <Form.Item name="description" label="Mô tả">
          <Input.TextArea rows={3} />
        </Form.Item>
        <Form.Item name="imageUrl" label="URL hình ảnh">
          <Input />
        </Form.Item>
        <Form.Item
          name="limitedQuantity"
          label="Hạn chế số lượng"
          valuePropName="checked"
        >
          <Switch />
        </Form.Item>
        <Form.Item
          name="quantityAvailable"
          label="Số lượng có sẵn"
          rules={[{ type: "number", min: 0, message: "Phải ≥ 0!" }]}
        >
          <InputNumber
            style={{ width: "100%" }}
            min={0}
            disabled={!form.getFieldValue("limitedQuantity")}
          />
        </Form.Item>

        <h4>Danh sách món:</h4>
        {loadingFoods ? (
          <Spin />
        ) : (
          <>
            {selectedFoods.map((it, idx) => (
              <Card key={idx} size="small" style={{ marginBottom: 8 }}>
                <Space>
                  <Select
                    placeholder="Chọn món"
                    style={{ width: 200 }}
                    value={it.foodItemId || undefined}
                    onChange={(v) => updateItem(idx, "foodItemId", v)}
                  >
                    {foods.map((f) => (
                      <Option key={f.foodItemId} value={f.foodItemId}>
                        {f.name} – {f.price.toLocaleString()}đ
                      </Option>
                    ))}
                  </Select>
                  <InputNumber
                    min={1}
                    value={it.quantity}
                    onChange={(v) => updateItem(idx, "quantity", v || 1)}
                  />
                  <Button danger onClick={() => removeItem(idx)}>
                    Xóa
                  </Button>
                </Space>
              </Card>
            ))}
            <Button block type="dashed" onClick={addItem}>
              + Thêm món
            </Button>
          </>
        )}
        {selectedFoods.length > 0 && (
          <div
            style={{
              padding: 12,
              background: "#f5f5f5",
              borderRadius: 4,
              marginTop: 12,
            }}
          >
            Tổng giá: {totalPrice().toLocaleString()}đ
          </div>
        )}
      </Form>
    </Modal>
  );
};

export default AddComboModal;
