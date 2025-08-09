import React, { useEffect, useState } from "react";
import {
  Modal,
  Form,
  Input,
  DatePicker,
  InputNumber,
  Select,
  Button,
  Spin,
  Row,
  Col,
  Image,
} from "antd";
import dayjs from "dayjs";
import {
  useLoyaltyList,
  useLoyaltyTiers,
  usePromotionCRUD,
} from "../../hooks/index.ts";

const { TextArea } = Input;

const UpdatePromotionModal: React.FC<{
  visible: boolean;
  promotionId: string | null;
  onClose: () => void;
}> = ({ visible, promotionId, onClose }) => {
  const [form] = Form.useForm();
  const { fetchPromotionDetail, promotionDetail, updatePromotion, isLoading } =
    usePromotionCRUD();
  const { loyalties, fetchAllLoyalties } = useLoyaltyList();
  const [selectedLoyaltyId, setSelectedLoyaltyId] = useState<number | null>(
    null
  );
  const { tiers, fetchTiers } = useLoyaltyTiers(selectedLoyaltyId);
  const [loadingDetail, setLoadingDetail] = useState(false);

  useEffect(() => {
    fetchAllLoyalties();
  }, []);
  useEffect(() => {
    if (visible && promotionId) {
      setLoadingDetail(true);
      fetchPromotionDetail(promotionId).finally(() => setLoadingDetail(false));
    }
  }, [visible, promotionId]);
  useEffect(() => {
    if (promotionDetail) {
      const fallbackTierId =
        promotionDetail.requiredLoyaltyTierId ?? loyalties[0].id;
      setSelectedLoyaltyId(fallbackTierId);
      form.setFieldsValue({
        title: promotionDetail.title,
        description: promotionDetail.description,
        startDate: dayjs(promotionDetail.startDate),
        endDate: dayjs(promotionDetail.endDate),
        discountValue: promotionDetail.discountValue ?? 0,
        minimumOrderValue: promotionDetail.minimumOrderValue ?? 0,
        imageUrl: promotionDetail.imageUrl,
        requiredLoyaltyTierId: fallbackTierId,
      });
      setImageUrl(promotionDetail.imageUrl || "");
    }
  }, [promotionDetail]);
  useEffect(() => {
    if (selectedLoyaltyId) fetchTiers();
  }, [selectedLoyaltyId]);

  const onFinish = async (values: any) => {
    await updatePromotion(promotionId!, {
      ...values,
      startDate: dayjs(values.startDate).toISOString(),
      endDate: dayjs(values.endDate).toISOString(),
      discountType: "PERCENTAGE",
    });
    onClose();
  };

  const handleClose = () => {
    form.resetFields();
    setImageUrl("");
    setSelectedLoyaltyId(null);
    onClose();
  };

  const [imageUrl, setImageUrl] = useState<string>("");

  return (
    <Modal
      visible={visible}
      title="Update Promotion"
      footer={null}
      width={800}
      onCancel={handleClose}
    >
      {loadingDetail ? (
        <Spin />
      ) : (
        <Form
          form={form}
          layout="vertical"
          onFinish={onFinish}
          initialValues={{
            discountValue: 0,
            minimumOrderValue: 0,
          }}
        >
          <Row gutter={24}>
            {/* Left Column - Promotion Information */}
            <Col xs={24} md={16}>
              <Row gutter={16}>
                <Col xs={24}>
                  <Form.Item
                    label="Tiêu đề khuyến mãi"
                    name="title"
                    rules={[
                      {
                        required: true,
                        message: "Vui lòng nhập tiêu đề khuyến mãi",
                      },
                    ]}
                  >
                    <Input placeholder="Nhập tiêu đề khuyến mãi" />
                  </Form.Item>
                </Col>
              </Row>

              <Row gutter={16}>
                <Col xs={24} sm={12}>
                  <Form.Item
                    label="Ngày bắt đầu"
                    name="startDate"
                    rules={[
                      {
                        required: true,
                        message: "Vui lòng chọn ngày bắt đầu",
                      },
                    ]}
                  >
                    <DatePicker
                      showTime
                      format="DD/MM/YYYY HH:mm:ss"
                      style={{ width: "100%" }}
                      placeholder="Chọn ngày bắt đầu"
                    />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={12}>
                  <Form.Item
                    label="Ngày kết thúc"
                    name="endDate"
                    rules={[
                      {
                        required: true,
                        message: "Vui lòng chọn ngày kết thúc",
                      },
                    ]}
                  >
                    <DatePicker
                      showTime
                      format="DD/MM/YYYY HH:mm:ss"
                      style={{ width: "100%" }}
                      placeholder="Chọn ngày kết thúc"
                    />
                  </Form.Item>
                </Col>
              </Row>

              <Row gutter={16}>
                <Col xs={24} sm={12}>
                  <Form.Item
                    label="Giá trị giảm giá"
                    name="discountValue"
                    rules={[
                      {
                        required: true,
                        message: "Vui lòng nhập giá trị giảm giá",
                      },
                    ]}
                  >
                    <InputNumber
                      min={0}
                      style={{ width: "100%" }}
                      placeholder="Nhập giá trị giảm giá"
                      formatter={(value) => `${value} %`}
                      // parser={value => value!.replace(/%|VND|\s/g, '')}
                    />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={12}>
                  <Form.Item
                    label="Giá trị đơn hàng tối thiểu"
                    name="minimumOrderValue"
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

                      // parser={value => value!.replace(/%|VND|\s/g, '')}
                    />
                  </Form.Item>
                </Col>
              </Row>

              <Form.Item
                label="Mô tả khuyến mãi"
                name="description"
                rules={[
                  {
                    required: true,
                    message: "Vui lòng nhập mô tả khuyến mãi",
                  },
                ]}
              >
                <TextArea
                  rows={4}
                  placeholder="Nhập mô tả chi tiết về khuyến mãi"
                />
              </Form.Item>

              <Form.Item
                name="requiredLoyaltyTierId"
                label="Hạng thành viên tối thiểu để áp dụng"
              >
                <Select placeholder="Chọn hạng thành viên" allowClear>
                  {tiers.map((tier) => (
                    <Select.Option key={tier.id} value={tier.id}>
                      {tier.tierName}
                    </Select.Option>
                  ))}
                </Select>
              </Form.Item>
            </Col>

            {/* Right Column - Image */}
            <Col xs={24} md={8}>
              <Form.Item
                label="URL hình ảnh"
                name="imageUrl"
                rules={[
                  { required: true, message: "Vui lòng nhập URL hình ảnh" },
                ]}
              >
                <Input
                  placeholder="Nhập URL hình ảnh"
                  onChange={(e) => setImageUrl(e.target.value)}
                />
              </Form.Item>

              {imageUrl && (
                <div style={{ textAlign: "center", marginTop: "16px" }}>
                  <Image
                    width={200}
                    src={imageUrl}
                    alt="Promotion Preview"
                    style={{ borderRadius: "8px" }}
                    fallback="https://via.placeholder.com/300?text=Không+có+hình+ảnh"
                  />
                  <div style={{ marginTop: "8px", color: "#666" }}>
                    Xem trước hình ảnh
                  </div>
                </div>
              )}
            </Col>
          </Row>

          <div style={{ textAlign: "center", marginTop: "32px" }}>
            <Button
              type="default"
              onClick={onClose}
              style={{ marginRight: "16px" }}
            >
              Hủy bỏ
            </Button>
            <Button
              type="primary"
              htmlType="submit"
              loading={isLoading}
              size="large"
            >
              {isLoading ? "Đang cập nhật..." : "Cập nhật khuyến mãi"}
            </Button>
          </div>
        </Form>
      )}
    </Modal>
  );
};
export default UpdatePromotionModal;
