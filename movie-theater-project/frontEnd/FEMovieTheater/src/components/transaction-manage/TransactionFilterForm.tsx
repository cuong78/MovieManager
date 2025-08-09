import React from "react";
import { Form, Input, Button, DatePicker, Select, Space } from "antd";
import { SearchOutlined } from "@ant-design/icons";
import { TransactionSearchRequest } from "../../interfaces/index.ts";

const { RangePicker } = DatePicker;

interface Props {
  onSearch: (req: TransactionSearchRequest) => void;
}

const TransactionFilterForm: React.FC<Props> = ({ onSearch }) => {
  const [form] = Form.useForm();

  const submit = () => {
    const { email, bookingId, status, dateRange } = form.getFieldsValue();
    onSearch({
      email,
      bookingId,
      status,
      fromDate: dateRange?.[0]?.toISOString(),
      toDate: dateRange?.[1]?.toISOString(),
    });
  };

  return (
    <Form
      form={form}
      layout="inline"
      onFinish={submit}
      style={{ marginBottom: 16 }}
    >
      <Form.Item name="email">
        <Input placeholder="Email khách hàng" allowClear />
      </Form.Item>
      <Form.Item name="bookingId">
        <Input placeholder="Mã booking" allowClear />
      </Form.Item>
      <Form.Item name="status">
        <Select placeholder="Trạng thái" allowClear style={{ width: 120 }}>
          <Select.Option value="SUCCESS">Thành công</Select.Option>
          <Select.Option value="FAILED">Thất bại</Select.Option>
          <Select.Option value="PENDING">Chờ xử lý</Select.Option>
        </Select>
      </Form.Item>
      <Form.Item name="dateRange">
        <RangePicker
          showTime
          format="DD/MM/YYYY HH:mm"
          placeholder={["Từ ngày", "Đến ngày"]}
        />
      </Form.Item>
      <Form.Item>
        <Space>
          <Button type="primary" htmlType="submit" icon={<SearchOutlined />}>
            Tìm kiếm
          </Button>
          <Button htmlType="reset" onClick={() => form.resetFields()}>
            Đặt lại
          </Button>
        </Space>
      </Form.Item>
    </Form>
  );
};

export default TransactionFilterForm;
