import React, { useEffect } from "react";
import { Modal, Table, Button } from "antd";
import { ColumnsType } from "antd/es/table";
import { LoyaltyTierResponse } from "../../interfaces/index.ts";
import { useLoyaltyTiers } from "../../hooks/index.ts";

type Props = {
  visible: boolean;
  program: any;
  onClose: () => void;
  onEditTier: (tierId: number) => void;
};

const TierListModal: React.FC<Props> = ({
  visible,
  program,
  onClose,
  onEditTier,
}) => {
  const { tiers, isLoading, fetchTiers } = useLoyaltyTiers(program?.id ?? null);

  useEffect(() => {
    if (visible && program) fetchTiers();
  }, [visible, program]);

  const columns: ColumnsType<LoyaltyTierResponse> = [
    { title: "Tên tier", dataIndex: "tierName", key: "tierName" },
    {
      title: "Điểm yêu cầu",
      dataIndex: "thresholdPoints",
      key: "thresholdPoints",
    },
    {
      title: "% Giảm giá",
      dataIndex: "discountPercentage",
      key: "discountPercentage",
      render: (v) => `${v}%`,
    },
    {
      title: "Hành động",
      key: "action",
      render: (_, rec) => (
        <Button type="link" onClick={() => onEditTier(rec.id)}>
          Chỉnh sửa
        </Button>
      ),
    },
  ];

  return (
    <Modal
      title={`Tier của ${program?.programName}`}
      visible={visible}
      onCancel={onClose}
      footer={null}
      width={600}
    >
      <Table
        columns={columns}
        dataSource={tiers}
        loading={isLoading}
        rowKey="id"
        pagination={false}
      />
    </Modal>
  );
};
export default TierListModal;
