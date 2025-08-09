import React, { useEffect } from "react";
import {
  Modal,
  Form,
  Input,
  InputNumber,
  DatePicker,
  message,
  Spin,
} from "antd";
import { useTierDetail, useUpdateTier } from "../../hooks/index";
import dayjs from "dayjs";

type UpdateTierRequest = {
  tierName: string;
  thresholdPoints: number;
  discountPercentage: number;
  effectiveFrom?: string;
};

interface Props {
  visible: boolean;
  tierId: number | null;
  onClose: () => void;
}

const EditTierModal: React.FC<Props> = ({ visible, tierId, onClose }) => {
  const [form] = Form.useForm<UpdateTierRequest>();
  const { tier, isLoading: loadingTier, fetchTier } = useTierDetail(tierId);
  const { updateTier, isLoading: updating } = useUpdateTier();

  // Khi mở modal, reset form và fetch lại dữ liệu
  useEffect(() => {
    if (visible) {
      form.resetFields();
      tierId && fetchTier();
    }
  }, [visible, tierId, fetchTier, form]);


  useEffect(() => {
    if (tier) {
      form.setFieldsValue({
        tierName: tier.tierName,
        thresholdPoints: tier.thresholdPoints,
        discountPercentage: tier.discountPercentage,
        ...(tier.effectiveFrom && {
          effectiveFrom: tier.effectiveFrom
        })
      });
    }
  }, [tier, form]);

  const handleOk = async () => {
    try {
      const vals = await form.validateFields();
      const eff = vals.effectiveFrom as unknown as dayjs.Dayjs;
      await updateTier(tierId!, {
        tierName: vals.tierName,
        thresholdPoints: vals.thresholdPoints,
        discountPercentage: vals.discountPercentage,
        effectiveFrom: eff.format("YYYY-MM-DD"),
      });
      message.success("Cập nhật tier thành công");
      onClose();
    } catch {
      message.error("Cập nhật tier thất bại");
    }
  };

  return (
    <Modal
      title="Chỉnh sửa tier"
      visible={visible}
      onCancel={onClose}
      onOk={handleOk}
      confirmLoading={updating}
    >
      {loadingTier ? (
        <Spin />
      ) : (
        <Form form={form} layout="vertical">
          <Form.Item
            name="tierName"
            label="Tên tier"
            rules={[{ required: true, message: "Vui lòng nhập tên tier" }]}
          >
            <Input />
          </Form.Item>

          <Form.Item
            name="thresholdPoints"
            label="Điểm yêu cầu"
            rules={[{ required: true, message: "Vui lòng nhập điểm yêu cầu" }]}
          >
            <InputNumber min={0} style={{ width: "100%" }} />
          </Form.Item>

          <Form.Item
            name="discountPercentage"
            label="% Giảm giá"
            rules={[{ required: true, message: "Vui lòng nhập % giảm giá" }]}
          >
            <InputNumber min={0} max={100} style={{ width: "100%" }} />
          </Form.Item>

          <Form.Item
            name="effectiveFrom"
            label="Ngày hiệu lực"
            rules={[{ required: true, message: "Vui lòng chọn ngày hiệu lực" }]}
          >
            <DatePicker style={{ width: "100%" }} />
          </Form.Item>
        </Form>
      )}
    </Modal>
  );
};

export default EditTierModal;
