import React, { useEffect, useState } from "react";
import {
  Form,
  InputNumber,
  Button,
  DatePicker,
  Card,
  Typography,
  Space,
  message,
  Alert,
} from "antd";
import dayjs from "dayjs";
import { apiGetShowtimeDetailById } from "../../apis/index.ts";

const { Title } = Typography;

interface EditShowtimeDetailProps {
  showtimeDetailId: string;
  onClose: () => void;
}

const EditShowtimeDetail: React.FC<EditShowtimeDetailProps> = ({
  showtimeDetailId,
  onClose,
}) => {
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [detail, setDetail] = useState<any>(null);

  useEffect(() => {
    const fetchDetail = async () => {
      setLoading(true);
      const res = await apiGetShowtimeDetailById(showtimeDetailId);
      if (res) {
        setDetail(res);
        form.setFieldsValue({
          basePrice: res.basePrice,
          startTime: res.startTime ? dayjs(res.startTime) : undefined,
          endTime: res.endTime ? dayjs(res.endTime) : undefined,
        });
      }
      setLoading(false);
    };
    fetchDetail();
  }, [showtimeDetailId, form]);

  const onFinish = async (values: any) => {
    message.info("API update chưa có, chỉ demo validate và đóng popup.");
    onClose();
  };

  if (loading) {
    return <div style={{ textAlign: "center", padding: 40 }}>Loading...</div>;
  }

  return (
    <div style={{ padding: "24px" }}>
      <Title level={3}>Edit Showtime Detail</Title>
      <Alert
        type="warning"
        showIcon
        message="API update chưa có, chỉ cho phép chỉnh sửa tạm thời."
        style={{ marginBottom: 16 }}
      />
      <Card>
        <Form form={form} layout="vertical" onFinish={onFinish}>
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
          <Form.Item
            name="endTime"
            label="End Time"
            rules={[{ required: true, message: "Please select end time" }]}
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
                Save
              </Button>
              <Button onClick={onClose}>Cancel</Button>
            </Space>
          </Form.Item>
        </Form>
      </Card>
    </div>
  );
};

export default EditShowtimeDetail;
