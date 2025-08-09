import React from "react";
import { Modal } from "antd";
import {
  Card,
  Form,
  InputNumber,
  Input,
  DatePicker,
  Space,
  Button,
} from "antd";
import { CouponRequest } from "../../interfaces/index";
import { useCouponCRUD } from "../../hooks/index";
import dayjs from "dayjs";

interface AddCouponModalProps {
  visible: boolean;
  onClose: () => void;
}

const AddCouponModal: React.FC<AddCouponModalProps> = ({
  visible,
  onClose,
}) => {
  const [form] = Form.useForm();
  const { fetchCreateCoupon, isLoading } = useCouponCRUD();

  const onFinish = async (values: any) => {
    try {
      const couponData: CouponRequest = {
        name: values.name,
        code: values.code,
        discountValue: values.discountValue,
        expirationDate: dayjs(values.expirationDate).toISOString(),
        usageLimit: values.usageLimit,
      };
      await fetchCreateCoupon(couponData);
      form.resetFields();
      onClose();
    } catch (error) {}
  };

  return (
    <Modal
      visible={visible}
      title="Add New Coupon"
      onCancel={onClose}
      footer={null}
      width={800}
      destroyOnClose
    >
      <Card bodyStyle={{ padding: 0 }}>
        <Form
          form={form}
          layout="vertical"
          onFinish={onFinish}
          initialValues={{ discountValue: 10, usageLimit: 100 }}
        >
          <Card
            title="Add New Coupon"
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
                placeholder="Select expiration date and time"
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
                  Create Coupon
                </Button>
              </Space>
            </Form.Item>
          </Card>
        </Form>
      </Card>
    </Modal>
  );
};

export default AddCouponModal;
