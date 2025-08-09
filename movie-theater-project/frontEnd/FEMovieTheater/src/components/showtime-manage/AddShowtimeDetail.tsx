import React, { useState } from "react";
import {
  Form,
  InputNumber,
  Button,
  DatePicker,
  Card,
  Typography,
  Space,
  Input,
} from "antd";
import { apiCreateShowtimeDetail } from "../../apis/index";

const { Title } = Typography;

interface AddShowtimeDetailProps {
  onClose: () => void;
}

const AddShowtimeDetail: React.FC<AddShowtimeDetailProps> = ({ onClose }) => {
  const [form] = Form.useForm();
  const [submitting, setSubmitting] = useState(false);

  const onFinish = async (values: any) => {
    try {
      setSubmitting(true);
      const payload = {
        basePrice: values.basePrice,
        startTime: values.startTime
          ? values.startTime.toISOString()
          : undefined,
      };
      const res = await apiCreateShowtimeDetail(payload, values.showtimeId);
      if (res) {
        form.resetFields();
        onClose();
      } else {
      }
    } catch (error) {
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div style={{ padding: "24px" }}>
      <Title level={3}>Add Showtime Detail</Title>
      <Card>
        <Form form={form} layout="vertical" onFinish={onFinish}>
          <Form.Item
            name="showtimeId"
            label="Showtime Id"
            rules={[
              { required: true, message: "Please input the showtime ID" },
            ]}
          >
            <Input placeholder="Enter showtime ID" />
          </Form.Item>
          <Form.Item
            name="basePrice"
            label="Base Price"
            rules={[{ required: true, message: "Please input the base price" }]}
          >
            <InputNumber min={0} style={{ width: "100%" }} />
          </Form.Item>
          <Form.Item
            name="startTime"
            label="Start Time"
            rules={[{ required: true, message: "Please select start time" }]}
          >
            <DatePicker
              showTime
              format="YYYY-MM-DD HH:mm:ss"
              style={{ width: "100%" }}
            />
          </Form.Item>
          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit" loading={submitting}>
                Add
              </Button>
              <Button onClick={onClose}>Cancel</Button>
            </Space>
          </Form.Item>
        </Form>
      </Card>
    </div>
  );
};

export default AddShowtimeDetail;
