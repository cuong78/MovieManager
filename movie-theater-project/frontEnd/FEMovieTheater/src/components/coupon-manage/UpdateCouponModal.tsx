// UpdateCouponModal.tsx
import React, { useEffect } from "react";
import { Modal } from "antd";
import {
  Form,
  Input,
  InputNumber,
  DatePicker,
  Button,
  Card,
  Space,
  Spin,
} from "antd";
import dayjs from "dayjs";
import { useCouponCRUD } from "../../hooks/index.ts";
import { CouponRequest } from "../../interfaces/index.ts";

interface UpdateCouponModalProps {
  visible: boolean;
  couponId: string | null;
  onClose: () => void;
}

const UpdateCouponModal: React.FC<UpdateCouponModalProps> = ({
  visible,
  couponId,
  onClose,
}) => {
  if (!couponId) return null;
  const [form] = Form.useForm();
  const { fetchCouponById, couponDetail, fetchUpdateCoupon, isLoading } =
    useCouponCRUD();

  useEffect(() => {
    fetchCouponById(couponId);
  }, [couponId]);

  useEffect(() => {
    if (couponDetail) {
      form.setFieldsValue({
        name: couponDetail.name,
        code: couponDetail.code,
        discountValue: couponDetail.discountValue,
        expirationDate: couponDetail.expirationDate
          ? dayjs(couponDetail.expirationDate)
          : undefined,
        usageLimit: couponDetail.usageLimit,
      });
    }
  }, [couponDetail]);

  const onFinish = async (values: any) => {
    try {
      const couponData: CouponRequest = {
        name: values.name,
        code: values.code,
        discountValue: values.discountValue,
        expirationDate: values.expirationDate
          ? values.expirationDate.toDate()
          : undefined,
        usageLimit: values.usageLimit,
      };
      await fetchUpdateCoupon(couponId, couponData);
      onClose();
    } catch {}
  };

  if (isLoading && !couponDetail) {
    return (
      <div style={{ padding: 24, textAlign: "center" }}>
        <Spin size="large" />
      </div>
    );
  }

  return (
    <Modal
      visible={visible}
      title="Update Coupon"
      onCancel={onClose}
      footer={null}
      width={800}
      destroyOnClose
    >
      <Card bodyStyle={{ padding: 0 }}>
        <Form form={form} layout="vertical" onFinish={onFinish}>
          <Card
            title="Update Coupon"
            bordered={false}
            style={{ maxWidth: 800, margin: "0 auto" }}
          >
            <Form.Item
              name="name"
              label="Coupon Name"
              rules={[{ required: true, message: "Please enter coupon name!" }]}
            >
              <Input placeholder="Enter coupon name" />
            </Form.Item>

            <Form.Item
              name="code"
              label="Coupon Code"
              rules={[
                { required: true, message: "Please enter coupon code!" },
                {
                  pattern: /^[A-Z0-9]+$/,
                  message:
                    "Code must contain only uppercase letters and numbers!",
                },
              ]}
            >
              <Input placeholder="Enter coupon code (e.g., SUMMER2024)" />
            </Form.Item>

            <Form.Item
              name="discountValue"
              label="Discount Value (%)"
              rules={[
                { required: true, message: "Please enter discount value!" },
                {
                  type: "number",
                  min: 0.01,
                  max: 100,
                  message: "Discount must be between 0.01% and 100%!",
                },
              ]}
            >
              <InputNumber
                placeholder="Enter discount percentage"
                min={0.01}
                max={100}
                step={0.01}
                style={{ width: "100%" }}
              />
            </Form.Item>

            <Form.Item name="expirationDate" label="Expiration Date">
              <DatePicker
                showTime
                format="YYYY-MM-DD HH:mm:ss"
                style={{ width: "100%" }}
                disabledDate={(current) =>
                  !!current && current.isBefore(dayjs().startOf("day"))
                }
              />
            </Form.Item>

            <Form.Item
              name="usageLimit"
              label="Usage Limit"
              rules={[
                {
                  type: "number",
                  min: 1,
                  message: "Usage limit must be at least 1!",
                },
              ]}
            >
              <InputNumber
                placeholder="Enter usage limit (optional)"
                min={1}
                style={{ width: "100%" }}
              />
            </Form.Item>

            <Form.Item>
              <Space style={{ float: "right" }}>
                <Button
                  onClick={() => {
                    form.resetFields();
                    onClose();
                  }}
                >
                  Cancel
                </Button>
                <Button type="primary" htmlType="submit" loading={isLoading}>
                  Update Coupon
                </Button>
              </Space>
            </Form.Item>
          </Card>
        </Form>
      </Card>
    </Modal>
  );
};

export default UpdateCouponModal;
