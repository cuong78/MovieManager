import React, { useEffect, useState } from "react";
import {
  Modal,
  Form,
  Input,
  DatePicker,
  InputNumber,
  Select,
  Button,
  Row,
  Col,
} from "antd";
import dayjs from "dayjs";
import {
  useLoyaltyList,
  useLoyaltyTiers,
  usePromotionCRUD,
} from "../../hooks/index.ts";

const { TextArea } = Input;

const AddPromotionModal: React.FC<{
  visible: boolean;
  onClose: () => void;
}> = ({ visible, onClose }) => {
  const [form] = Form.useForm();
  const { createPromotion, isLoading } = usePromotionCRUD();
  const { loyalties, fetchAllLoyalties } = useLoyaltyList();
  const [selectedLoyaltyId, setSelectedLoyaltyId] = useState<number | null>(
    null
  );
  const { tiers, fetchTiers } = useLoyaltyTiers(selectedLoyaltyId);

  useEffect(() => {
    fetchAllLoyalties();
  }, []);
  useEffect(() => {
    if (loyalties.length) setSelectedLoyaltyId(loyalties[0].id);
  }, [loyalties]);
  useEffect(() => {
    if (selectedLoyaltyId) fetchTiers();
  }, [selectedLoyaltyId]);

  const onFinish = async (values: any) => {
    await createPromotion({
      ...values,
      startDate: dayjs(values.startDate).toISOString(),
      endDate: dayjs(values.endDate).toISOString(),
      imageUrl: "image",
      discountType: "PERCENTAGE",
    });
    form.resetFields();
    onClose();
  };

  const validateEndDate = (_: any, value: any) => {
    const startDate = form.getFieldValue("startDate");
    if (startDate && value && dayjs(value).isBefore(dayjs(startDate))) {
      return Promise.reject(
        "Ngày và giờ kết thúc phải sau ngày và giờ bắt đầu"
      );
    }
    return Promise.resolve();
  };

  const validateDiscountValue = (_: any, value: number) => {
    if (value <= 0) {
      return Promise.reject("Giá trị giảm giá phải lớn hơn 0");
    }
    return Promise.resolve();
  };

  return (
    <Modal
      visible={visible}
      title="Add Promotion"
      footer={null}
      width={800}
      onCancel={onClose}
      destroyOnClose
    >
      <Form
        form={form}
        layout="vertical"
        onFinish={onFinish}
        initialValues={{
          discountValue: 0,
          minimumOrderValue: 0,
        }}
      >
        <Row gutter={16}>
          <Col span={12}>
            <Form.Item
              name="title"
              label="Tiêu đề khuyến mãi"
              rules={[
                { required: true, message: "Vui lòng nhập tiêu đề khuyến mãi" },
              ]}
            >
              <Input placeholder="Nhập tiêu đề khuyến mãi" />
            </Form.Item>

            <Form.Item
              name="startDate"
              label="Ngày và giờ bắt đầu"
              rules={[
                {
                  required: true,
                  message: "Vui lòng chọn ngày và giờ bắt đầu",
                },
              ]}
            >
              <DatePicker
                showTime={{
                  format: "HH:mm",
                  defaultValue: dayjs("00:00", "HH:mm"),
                }}
                style={{ width: "100%" }}
                format="DD/MM/YYYY HH:mm"
                placeholder="Chọn ngày và giờ bắt đầu"
                disabledDate={(current) =>
                  current && current < dayjs().startOf("day")
                }
              />
            </Form.Item>

            <Form.Item
              name="endDate"
              label="Ngày và giờ kết thúc"
              rules={[
                {
                  required: true,
                  message: "Vui lòng chọn ngày và giờ kết thúc",
                },
                { validator: validateEndDate },
              ]}
            >
              <DatePicker
                showTime={{
                  format: "HH:mm",
                  defaultValue: dayjs("23:59", "HH:mm"),
                }}
                style={{ width: "100%" }}
                format="DD/MM/YYYY HH:mm"
                placeholder="Chọn ngày và giờ kết thúc"
                disabledDate={(current) =>
                  current && current < dayjs().startOf("day")
                }
              />
            </Form.Item>
          </Col>

          <Col span={12}>
            <Form.Item
              name="discountValue"
              label="Giá trị giảm giá"
              rules={[
                { required: true, message: "Vui lòng nhập giá trị giảm giá" },
                { validator: validateDiscountValue },
              ]}
            >
              <InputNumber
                min={0}
                style={{ width: "100%" }}
                placeholder="Nhập số tiền giảm"
                formatter={(value) => {
                  return `${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ",");
                }}
                // parser={(value) => value ? value.replace(/[^\d]/g, '') : ''}
              />
            </Form.Item>

            <Form.Item
              name="minimumOrderValue"
              label="Giá trị đơn hàng tối thiểu"
              rules={[
                {
                  required: true,
                  message: "Vui lòng nhập giá trị đơn hàng tối thiểu",
                },
              ]}
            >
              <InputNumber
                min={0}
                style={{ width: "100%" }}
                placeholder="Nhập giá trị đơn hàng tối thiểu"
                formatter={(value) => {
                  return `${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ",");
                }}
                // parser={(value) => value ? value.replace(/[^\d]/g, '') : ''}
              />
            </Form.Item>
          </Col>
        </Row>

        <Form.Item
          name="description"
          label="Mô tả khuyến mãi"
          rules={[
            { required: true, message: "Vui lòng nhập mô tả khuyến mãi" },
          ]}
        >
          <TextArea
            rows={4}
            placeholder="Nhập mô tả chi tiết về khuyến mãi"
            showCount
            maxLength={500}
          />
        </Form.Item>

        <Form.Item
          name="requiredLoyaltyTierId"
          label="Hạng thành viên tối thiểu để áp dụng"
          // Không còn rules required
        >
          <Select placeholder="Chọn hạng thành viên" allowClear>
            {tiers.map((tier) => (
              <Select.Option key={tier.id} value={tier.id}>
                {tier.tierName}
              </Select.Option>
            ))}
          </Select>
        </Form.Item>

        <Form.Item>
          <Button
            type="primary"
            htmlType="submit"
            loading={isLoading}
            style={{ marginRight: 16 }}
          >
            Tạo khuyến mãi
          </Button>
          <Button htmlType="button" onClick={() => form.resetFields()}>
            Đặt lại
          </Button>
        </Form.Item>
      </Form>
    </Modal>
  );
};
export default AddPromotionModal;
