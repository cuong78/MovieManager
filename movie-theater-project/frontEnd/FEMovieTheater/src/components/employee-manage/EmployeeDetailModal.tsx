import React from "react";
import { Modal, Descriptions, Typography, Tag, Spin } from "antd";
import { EmployeeResponse } from "../../interfaces/index";

type Props = {
  visible: boolean;
  detail: EmployeeResponse | null;
  loading: boolean;
  onClose: () => void;
};

const EmployeeDetailModal: React.FC<Props> = ({
  visible,
  detail,
  loading,
  onClose,
}) => (
  <Modal
    title="Employee Details"
    visible={visible}
    onCancel={onClose}
    footer={null}
  >
    {loading ? (
      <Spin />
    ) : (
      detail && (
        <>
          <div style={{ marginBottom: "20px" }}>
            <Typography.Title level={3} style={{ margin: 0 }}>
              {detail.fullName}
            </Typography.Title>
            <Tag
              color={
                detail.role === "ADMIN"
                  ? "red"
                  : detail.role === "EMPLOYEE"
                  ? "blue"
                  : "green"
              }
            >
              {detail.role || "EMPLOYEE"}
            </Tag>
            <Tag color={detail.status === "ACTIVE" ? "green" : "red"}>
              {detail.status || "ACTIVE"}
            </Tag>
          </div>
          <Descriptions bordered column={2} size="small">
            <Descriptions.Item label="ID">{detail.userId}</Descriptions.Item>
            <Descriptions.Item label="Email">{detail.email}</Descriptions.Item>
            <Descriptions.Item label="Phone">
              {detail.phoneNumber}
            </Descriptions.Item>
            <Descriptions.Item label="Identity Card">
              {detail.identityCard}
            </Descriptions.Item>
            <Descriptions.Item label="Address" span={2}>
              {detail.address}
            </Descriptions.Item>
          </Descriptions>
        </>
      )
    )}
  </Modal>
);

export default EmployeeDetailModal;
