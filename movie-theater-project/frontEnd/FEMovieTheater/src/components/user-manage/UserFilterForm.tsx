import React from "react";
import { Form, Input, Select, Button, Card, Row, Col } from "antd";
import { CustomerFilterRequest } from "../../interfaces/modules/user.ts";

interface Props {
  visible: boolean;
  form: any;
  loading: boolean;
  onSearch: (values: CustomerFilterRequest) => void;
  onReset: () => void;
}

const UserFilterForm: React.FC<Props> = ({
  visible,
  form,
  loading,
  onSearch,
  onReset,
}) => {
  if (!visible) return null;
  return (
    <Card style={{ marginBottom: 16 }}>
      <Form form={form} onFinish={onSearch} layout="vertical">
        <Row gutter={16}>
          <Col span={6}>
            <Form.Item name="keyword" label="Từ khóa">
              <Input placeholder="Tên, email, SĐT..." />
            </Form.Item>
          </Col>
          <Col span={6}>
            <Form.Item name="loyaltyTier" label="Hạng thành viên">
              <Input placeholder="Nhập hạng..." />
            </Form.Item>
          </Col>
          <Col span={6}>
            <Form.Item name="minBookingCount" label="Min số lần đặt">
              <Input type="number" placeholder="Tối thiểu..." />
            </Form.Item>
          </Col>
          <Col span={6}>
            <Form.Item name="maxBookingCount" label="Max số lần đặt">
              <Input type="number" placeholder="Tối đa..." />
            </Form.Item>
          </Col>
        </Row>
        <Row gutter={16}>
          <Col span={6}>
            <Form.Item name="minTotalSpending" label="Min chi tiêu">
              <Input type="number" placeholder="Tối thiểu..." />
            </Form.Item>
          </Col>
          <Col span={6}>
            <Form.Item name="maxTotalSpending" label="Max chi tiêu">
              <Input type="number" placeholder="Tối đa..." />
            </Form.Item>
          </Col>
          <Col span={6}>
            <Form.Item name="sortBy" label="Sắp xếp theo">
              <Select placeholder="Chọn trường">
                <Select.Option value="bookingCount">Số lần đặt</Select.Option>
                <Select.Option value="lastOrderDate">
                  Ngày đặt cuối
                </Select.Option>
                <Select.Option value="loyaltyTier">
                  Hạng thành viên
                </Select.Option>
              </Select>
            </Form.Item>
          </Col>
          <Col span={6}>
            <Form.Item name="sortDirection" label="Thứ tự">
              <Select placeholder="Chọn thứ tự">
                <Select.Option value="asc">Tăng dần</Select.Option>
                <Select.Option value="desc">Giảm dần</Select.Option>
              </Select>
            </Form.Item>
          </Col>
        </Row>
        <Row justify="end">
          <Button onClick={onReset} style={{ marginRight: 8 }}>
            Reset
          </Button>
          <Button type="primary" htmlType="submit" loading={loading}>
            Tìm kiếm
          </Button>
        </Row>
      </Form>
    </Card>
  );
};

export default UserFilterForm;
