import React, { useEffect, useState } from "react";
import {
  Modal,
  Form,
  Select,
  InputNumber,
  Input,
  Descriptions,
  Tag,
  Spin,
  message,
} from "antd";
import {
  useSearchCustomerById,
  useAdjustLoyaltyPoints,
} from "../../hooks/index.ts";
import { CustomerLoyaltyInfo } from "../../interfaces/index.ts";

type Props = {
  visible: boolean;
  userId: string;
  onClose: () => void;
  onAdjusted?: () => void; // callback khi điều chỉnh xong
};

const { Option } = Select;

const AdjustLoyaltyModal: React.FC<Props> = ({
  visible,
  userId,
  onClose,
  onAdjusted,
}) => {
  const [form] = Form.useForm<{
    adjustmentType: "ADD" | "SUBTRACT";
    pointAmount: number;
    reason: string;
  }>();

  const { search: fetchUser, isLoading: loadingUser } = useSearchCustomerById();
  const { adjust, isLoading: adjusting } = useAdjustLoyaltyPoints();
  const [user, setUser] = useState<CustomerLoyaltyInfo | null>(null);

  useEffect(() => {
    if (visible) {
      fetchUser(Number(userId))
        .then((u) => setUser(u))
        .catch(() => {
          message.error("Không tải được thông tin user");
          onClose();
        });
    }
  }, [visible, userId]);

  const handleOk = async () => {
    try {
      const values = await form.validateFields();
      await adjust(userId, values);
      message.success("Điều chỉnh điểm thành công!");
      onAdjusted?.();
      onClose();
      form.resetFields();
    } catch (err) {
      message.error("Điều chỉnh điểm thất bại!");
    }
  };

  return (
    <Modal
      title={`Điều chỉnh loyalty – ${user?.fullName || ""}`}
      visible={visible}
      onCancel={() => {
        form.resetFields();
        onClose();
      }}
      onOk={handleOk}
      confirmLoading={adjusting}
      okText="Lưu"
      cancelText="Hủy"
    >
      {loadingUser || !user ? (
        <div style={{ textAlign: "center", padding: 20 }}>
          <Spin />
        </div>
      ) : (
        <>
          <Descriptions column={1} size="small" bordered>
            <Descriptions.Item label="ID">{user.userId}</Descriptions.Item>
            <Descriptions.Item label="Họ tên">
              {user.fullName}
            </Descriptions.Item>
            <Descriptions.Item label="Email">{user.email}</Descriptions.Item>
            <Descriptions.Item label="Điểm">
              {user.loyaltyPoints}
            </Descriptions.Item>
            <Descriptions.Item label="Điểm hiện tại">
              {user.currentPoints}
            </Descriptions.Item>
            <Descriptions.Item label="Điểm cần để tới tier tiếp theo">
              {user.pointsToNextTier}
            </Descriptions.Item>
            <Descriptions.Item label="Tier hiện tại">
              {user.currentTierName ? (
                <Tag color="gold">{user.currentTierName}</Tag>
              ) : (
                <Tag>Chưa có</Tag>
              )}
            </Descriptions.Item>
          </Descriptions>

          <Form form={form} layout="vertical" style={{ marginTop: 16 }}>
            <Form.Item
              name="adjustmentType"
              label="Loại điều chỉnh"
              rules={[{ required: true, message: "Chọn loại điều chỉnh" }]}
            >
              <Select placeholder="Chọn loại">
                <Option value="ADD">Cộng điểm</Option>
                <Option value="SUBTRACT">Trừ điểm</Option>
              </Select>
            </Form.Item>
            <Form.Item
              name="pointAmount"
              label="Số điểm"
              rules={[
                { required: true, message: "Nhập số điểm" },
                { type: "number", min: 1, message: "Phải lớn hơn 0" },
              ]}
            >
              <InputNumber style={{ width: "100%" }} />
            </Form.Item>
            <Form.Item
              name="reason"
              label="Lý do"
              rules={[{ required: true, message: "Nhập lý do" }]}
            >
              <Input />
            </Form.Item>
          </Form>
        </>
      )}
    </Modal>
  );
};

export default AdjustLoyaltyModal;
