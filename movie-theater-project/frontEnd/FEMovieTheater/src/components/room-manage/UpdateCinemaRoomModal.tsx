import React, { useEffect, useState } from "react";
import { Modal } from "antd";
import { Form, Input, Select, InputNumber, Button, Row, Col, Spin } from "antd";
import { useCinemaRoomCRUD } from "../../hooks/index.ts";
import { UpdateCinemaRoomRequest } from "../../interfaces/index.ts";

interface UpdateCinemaRoomModalProps {
  visible: boolean;
  roomId: string | null;
  onClose: () => void;
}

const screenTypeOptions = [
  { value: "STANDARD", label: "STANDARD" },
  { value: "IMAX", label: "IMAX" },
  { value: "DOLBY", label: "DOLBY" },
];

const UpdateCinemaRoomModal: React.FC<UpdateCinemaRoomModalProps> = ({
  visible,
  roomId,
  onClose,
}) => {
  if (!roomId) return null;

  const [form] = Form.useForm();
  const {
    fetchCinemaRoomDetail,
    cinemaRoomDetail,
    updateCinemaRoom,
    isLoading,
  } = useCinemaRoomCRUD();
  const [loadingDetail, setLoadingDetail] = useState(false);

  useEffect(() => {
    setLoadingDetail(true);
    fetchCinemaRoomDetail(roomId).finally(() => setLoadingDetail(false));
  }, [roomId]);

  useEffect(() => {
    if (cinemaRoomDetail) {
      form.setFieldsValue({
        roomName: cinemaRoomDetail.roomName,
        screenType: cinemaRoomDetail.screenType || "STANDARD",
        seatHang: Number(cinemaRoomDetail.seatHang),
        seatCot: Number(cinemaRoomDetail.seatCot),
      });
    }
  }, [cinemaRoomDetail]);

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();
      const updateData: UpdateCinemaRoomRequest = {
        roomName: values.roomName,
        screenType: values.screenType,
        seatHang: values.seatHang.toString(),
        seatCot: values.seatCot.toString(),
      };
      await updateCinemaRoom(roomId, updateData);
      onClose();
    } catch {}
  };

  if (loadingDetail) {
    return (
      <div style={{ textAlign: "center", padding: 24 }}>
        <Spin size="large" />
      </div>
    );
  }

  return (
    <Modal
      visible={visible}
      title="Update Cinema Room"
      onCancel={() => {
        onClose();
      }}
      footer={null}
      destroyOnClose
      width={600}
    >
      <Form
        form={form}
        layout="vertical"
        initialValues={{ screenType: "STANDARD", seatHang: 10, seatCot: 10 }}
      >
        <Row gutter={16}>
          <Col span={12}>
            <Form.Item
              name="roomName"
              label="Room Name"
              rules={[
                { required: true, message: "Please enter a room name" },
                { min: 2, message: "Room name must be at least 2 characters" },
              ]}
            >
              <Input placeholder="Enter room name" />
            </Form.Item>

            <Form.Item
              name="screenType"
              label="Screen Type"
              rules={[{ required: true, message: "Please select screen type" }]}
            >
              <Select options={screenTypeOptions} />
            </Form.Item>
          </Col>

          <Col span={12}>
            <Form.Item
              name="seatHang"
              label="Number of Rows"
              rules={[
                { required: true, message: "Please enter number of rows" },
                { type: "number", min: 1, message: "At least 1 row required" },
              ]}
            >
              <InputNumber min={1} style={{ width: "100%" }} />
            </Form.Item>

            <Form.Item
              name="seatCot"
              label="Number of Columns"
              rules={[
                { required: true, message: "Please enter number of columns" },
                {
                  type: "number",
                  min: 1,
                  message: "At least 1 column required",
                },
              ]}
            >
              <InputNumber min={1} style={{ width: "100%" }} />
            </Form.Item>
          </Col>
        </Row>

        <Form.Item style={{ textAlign: "right" }}>
          <Button onClick={onClose} style={{ marginRight: 8 }}>
            Cancel
          </Button>
          <Button type="primary" onClick={handleSubmit} loading={isLoading}>
            Update
          </Button>
        </Form.Item>
      </Form>
    </Modal>
  );
};

export default UpdateCinemaRoomModal;
