import React from "react";
import { Modal, Descriptions, Tag, Spin, Button } from "antd";
import { CinemaRoomResponse } from "../../interfaces/index.ts";

interface Props {
  visible: boolean;
  detail: CinemaRoomResponse | null;
  loading: boolean;
  onClose: () => void;
}

const CinemaRoomDetailModal: React.FC<Props> = ({
  visible,
  detail,
  loading,
  onClose,
}) => (
  <Modal
    visible={visible}
    title="Cinema Room Details"
    onCancel={onClose}
    footer={[<Button onClick={onClose}>Close</Button>]}
    width={600}
  >
    {loading || !detail ? (
      <div style={{ textAlign: "center", padding: 50 }}>
        <Spin size="large" />
      </div>
    ) : (
      <Descriptions bordered column={2} size="small">
        <Descriptions.Item label="Room Name" span={2}>
          {detail.roomName}
        </Descriptions.Item>
        <Descriptions.Item label="Rows">{detail.seatHang}</Descriptions.Item>
        <Descriptions.Item label="Columns">{detail.seatCot}</Descriptions.Item>
        <Descriptions.Item label="Screen Type">
          <Tag>{detail.screenType}</Tag>
        </Descriptions.Item>
        <Descriptions.Item label="Total Seats">
          {detail.totalSeats}
        </Descriptions.Item>
        <Descriptions.Item label="Normal Seats">
          {detail.totalNormalSeats}
        </Descriptions.Item>
        <Descriptions.Item label="VIP Seats">
          {detail.totalVipSeats}
        </Descriptions.Item>
        <Descriptions.Item label="Empty Normal">
          {detail.emptyNormalSeats}
        </Descriptions.Item>
        <Descriptions.Item label="Empty VIP">
          {detail.emptyVipSeats}
        </Descriptions.Item>
      </Descriptions>
    )}
  </Modal>
);
export default CinemaRoomDetailModal;
