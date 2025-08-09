import React from "react";
import { Modal, Descriptions, Typography, Image, Tag } from "antd";
import { PromotionResponse } from "../../interfaces/index";

const PromotionDetailModal: React.FC<{
  visible: boolean;
  detail: PromotionResponse | null;
  loading: boolean;
  onClose: () => void;
}> = ({ visible, detail, onClose }) => (
  <Modal
    visible={visible}
    title="Promotion Details"
    onCancel={onClose}
    footer={null}
    width={800}
    destroyOnClose
  >
    {detail && (
      <>
        <div style={{ display: "flex", gap: "20px", marginBottom: "20px" }}>
          <Image
            width={200}
            src={detail.imageUrl || "https://via.placeholder.com/300"}
            alt="Promotion poster"
            style={{ borderRadius: 8 }}
          />
          <div style={{ flex: 1 }}>
            <Typography.Title level={3} style={{ margin: "0 0 10px 0" }}>
              {detail.title}
            </Typography.Title>

            <Tag
              color={
                new Date() >= new Date(detail.startDate) &&
                new Date() <= new Date(detail.endDate)
                  ? "green"
                  : "red"
              }
              style={{ marginBottom: 10 }}
            >
              {new Date() >= new Date(detail.startDate) &&
              new Date() <= new Date(detail.endDate)
                ? "Đang hoạt động"
                : "Đã kết thúc"}
            </Tag>
          </div>
        </div>

        <Descriptions bordered column={2} size="small">
          <Descriptions.Item label="Ngày bắt đầu" span={1}>
            {new Date(detail.startDate).toLocaleDateString()}
          </Descriptions.Item>
          <Descriptions.Item label="Ngày kết thúc" span={1}>
            {new Date(detail.endDate).toLocaleDateString()}
          </Descriptions.Item>

          <Descriptions.Item label="Giá trị giảm" span={1}>
            {detail.discountValue}
            {"%"}
          </Descriptions.Item>
          <Descriptions.Item label="Phải chi tối thiểu" span={1}>
            {detail.minimumOrderValue ? `${detail.minimumOrderValue}đ` : "0đ"}
          </Descriptions.Item>
          <Descriptions.Item label="Hạng tối thiểu" span={1}>
            {detail.requiredLoyaltyTierId}
          </Descriptions.Item>

          <Descriptions.Item label="Mô tả" span={2}>
            {detail.description || "Không có mô tả"}
          </Descriptions.Item>

          <Descriptions.Item label="Mã khuyến mãi" span={2}>
            <Typography.Text copyable strong>
              {detail.promotionId}
            </Typography.Text>
          </Descriptions.Item>
        </Descriptions>
      </>
    )}
  </Modal>
);
export default PromotionDetailModal;
