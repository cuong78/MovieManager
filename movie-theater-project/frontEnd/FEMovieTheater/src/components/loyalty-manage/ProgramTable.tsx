import React from "react";
import { Table, Button, Tag, Typography } from "antd";
import { ColumnsType } from "antd/es/table";
import { LoyaltyResponse } from "../../interfaces/index";

const { Text } = Typography;

const statusColorMap = {
  ACTIVE: "green",
  INACTIVE: "red",
  DRAFT: "orange",
  ARCHIVED: "gray",
} as const;

type StatusKey = keyof typeof statusColorMap;

type Props = {
  data: LoyaltyResponse[];
  loading: boolean;
  pageSize: number;
  onViewTiers: (program: any) => void;
};

const ProgramTable: React.FC<Props> = ({
  data,
  loading,
  pageSize,
  onViewTiers,
}) => {
  const columns: ColumnsType<LoyaltyResponse> = [
    {
      title: "Tên chương trình",
      dataIndex: "programName",
      key: "programName",
      render: (t) => <Text strong>{t}</Text>,
    },
    {
      title: "Mô tả",
      dataIndex: "description",
      key: "description",
      ellipsis: true,
    },
    {
      title: "Trạng thái",
      dataIndex: "status",
      key: "status",
      render: (s: StatusKey) => (
        <Tag color={statusColorMap[s] || "default"}>{s}</Tag>
      ),
    },
    {
      title: "Ngày bắt đầu",
      dataIndex: "startDate",
      key: "startDate",
      render: (d) => new Date(d).toLocaleDateString(),
    },
    {
      title: "Ngày kết thúc",
      dataIndex: "endDate",
      key: "endDate",
      render: (d) => new Date(d).toLocaleDateString(),
    },
    {
      title: "Hành động",
      key: "action",
      render: (_, rec) => (
        <Button type="link" onClick={() => onViewTiers(rec)}>
          Xem tier
        </Button>
      ),
    },
  ];
  return (
    <Table
      columns={columns}
      dataSource={data}
      loading={loading}
      rowKey="id"
      pagination={{ pageSize }}
    />
  );
};
export default ProgramTable;
