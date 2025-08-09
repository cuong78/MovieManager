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
import {
  HandleComboRequest,
  FoodResponse,
  ComboResponse,
} from "../../interfaces/index.ts";
import { apiGetComboById, apiUpdateCombo } from "../../apis/index.ts";
import { apiGetAllFood } from "../../apis/index.ts";

const { Option } = Select;

interface EditComboModalProps {
  visible: boolean;
  comboId: string;
  onClose: () => void;
}

interface SelectedFoodItem {
  foodItemId: number;
  quantity: number;
  name: string;
}

const EditComboModal: React.FC<EditComboModalProps> = ({
  visible,
  comboId,
  onClose,
}) => {
  const [form] = Form.useForm<HandleComboRequest>();
  const [initialLoading, setInitialLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [foods, setFoods] = useState<FoodResponse[]>([]);
  const [comboData, setComboData] = useState<ComboResponse | null>(null);
  const [selectedFoods, setSelectedFoods] = useState<SelectedFoodItem[]>([]);
  const [loadingFoods, setLoadingFoods] = useState(true);

  useEffect(() => {
    if (!visible) return;
    setInitialLoading(true);
    Promise.all([apiGetAllFood(), apiGetComboById(comboId)])
      .then(([foodList, combo]) => {
        setFoods(foodList || []);
        if (combo) {
          setComboData(combo);
          form.setFieldsValue({
            name: combo.name,
            price: combo.price,
            limitedQuantity: combo.limitedQuantity,
            quantityAvailable: combo.quantityAvailable,
            description: combo.description || "",
            imageUrl: combo.imageUrl,
          });

          setSelectedFoods(
            (combo.items || []).map((it) => ({
              foodItemId: it.foodItemId,
              quantity: it.quantity,
              name: "",
            }))
          );
        } else {
          onClose();
        }
      })
      .catch(() => {
        onClose();
      })
      .finally(() => {
        setInitialLoading(false);
        setLoadingFoods(false);
      });
  }, [visible, comboId]);

  const addItem = () =>
    setSelectedFoods((s) => [...s, { foodItemId: 0, quantity: 1, name: "" }]);
  const removeItem = (i: number) =>
    setSelectedFoods((s) => s.filter((_, idx) => idx !== i));
  const updateItem = (i: number, f: keyof SelectedFoodItem, v: any) => {
    setSelectedFoods((s) => {
      const c = [...s];
      c[i] = { ...c[i], [f]: v };
      if (f === "foodItemId") {
        const fd = foods.find((x) => x.foodItemId === v);
        c[i].name = fd?.name || "";
      }
      return c;
    });
  };
  const totalPrice = () =>
    selectedFoods.reduce((sum, it) => {
      const fd = foods.find((x) => x.foodItemId === it.foodItemId);
      return sum + (fd?.price || 0) * it.quantity;
    }, 0);

  const handleOk = async () => {
    try {
      const vals = await form.validateFields();
      if (!selectedFoods.length) {
        message.error("Thêm ít nhất 1 món!");
        return;
      }
      setSaving(true);
      const payload: HandleComboRequest = {
        ...vals,
        items: selectedFoods.map((it) => ({
          foodItemId: it.foodItemId,
          quantity: it.quantity,
        })),
      };
      await apiUpdateCombo(comboId, payload);
      message.success("Cập nhật combo thành công!");
      onClose();
    } catch {
      message.error("Cập nhật thất bại!");
    } finally {
      setSaving(false);
    }
  };

  return (
    <Modal
      visible={visible}
      title="Chỉnh Sửa Combo"
      onCancel={onClose}
      onOk={handleOk}
      confirmLoading={saving}
      okText="Lưu"
      cancelText="Hủy"
      width={800}
      destroyOnClose
    >
      {initialLoading ? (
        <Spin />
      ) : (
        <Form form={form} layout="vertical">
          <Form.Item
            name="name"
            label="Tên combo"
            rules={[{ required: true }, { min: 2 }]}
          >
            <Input />
          </Form.Item>
          <Form.Item
            name="price"
            label="Giá combo"
            rules={[{ required: true, type: "number", min: 0 }]}
          >
            <InputNumber style={{ width: "100%" }} />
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
            rules={[{ type: "number", min: 0 }]}
          >
            <InputNumber
              style={{ width: "100%" }}
              disabled={!form.getFieldValue("limitedQuantity")}
            />
          </Form.Item>

          <h4>Danh sách món:</h4>
          {loadingFoods ? (
            <Spin />
          ) : (
            <>
              {selectedFoods.map((it, idx) => (
                <Card key={idx} size="small" style={{ margin: "8px 0" }}>
                  <Space>
                    <Select
                      style={{ width: 200 }}
                      value={it.foodItemId || undefined}
                      onChange={(v) => updateItem(idx, "foodItemId", v)}
                    >
                      {foods.map((f) => (
                        <Option key={f.foodItemId} value={f.foodItemId}>
                          {f.name}–{f.price.toLocaleString()}đ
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
      )}
    </Modal>
  );
};

export default EditComboModal;
