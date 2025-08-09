import React, { useState } from "react";
import { Modal, Form, Input, Select, Row, Col, InputNumber } from "antd";
import { useCinemaRoomCRUD } from "../../hooks/index.ts";
import { AddCinemaRoomRequest } from "../../interfaces/index.ts";

const screenTypeOptions = [
  { value: "STANDARD", label: "STANDARD" },
  { value: "IMAX", label: "IMAX" },
  { value: "DOLBY", label: "DOLBY" },
];

interface AddCinemaRoomModalProps {
  visible: boolean;
  onClose: () => void;
}

const AddCinemaRoomModal: React.FC<AddCinemaRoomModalProps> = ({
  visible,
  onClose,
}) => {
  const [form] = Form.useForm();
  const { createCinemaRoom, isLoading } = useCinemaRoomCRUD();
  const [submitting, setSubmitting] = useState(false);

  const handleOk = async () => {
    try {
      const values = await form.validateFields();
      setSubmitting(true);
      const cinemaRoomData: AddCinemaRoomRequest = {
        roomName: values.roomName,
        seatHang: values.seatHang.toString(),
        seatCot: values.seatCot.toString(),
        screenType: values.screenType,
      };
      await createCinemaRoom(cinemaRoomData);
      form.resetFields();
      onClose();
    } catch (error) {
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <Modal
      visible={visible}
      title="Add Cinema Room"
      onCancel={() => {
        form.resetFields();
        onClose();
      }}
      onOk={handleOk}
      confirmLoading={isLoading || submitting}
      okText="Add"
      cancelText="Cancel"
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
                {
                  type: "number",
                  min: 1,
                  message: "Number of rows must be at least 1",
                },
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
                  message: "Number of columns must be at least 1",
                },
              ]}
            >
              <InputNumber min={1} style={{ width: "100%" }} />
            </Form.Item>
          </Col>
        </Row>
      </Form>
    </Modal>
  );
};

export default AddCinemaRoomModal;
