import React from "react";
import { Table, Button, Switch, Input, Tabs } from "antd";
import type { ColumnsType } from "antd/es/table";
import { CouponResponse } from "../../interfaces/index";
import { CiEdit } from "react-icons/ci";
import { PlusOutlined, DeleteOutlined } from "@ant-design/icons";

const { Search } = Input;
const { TabPane } = Tabs;

type Props = {
  activeTab: string;
  onTabChange: (key: string) => void;
  onSearch: (val: string) => void;
  onAdd: () => void;
  onEdit: (id: string) => void;
  onDelete: (id: string) => void;
  onToggle: (id: string) => void;
  coupons: CouponResponse[];
  loading: boolean;
  page: number;
  pageSize: number;
  total: number;
  onPageChange: (page: number, size: number) => void;
};

const CouponTable: React.FC<Props> = ({
  activeTab,
  onTabChange,
  onSearch,
  onAdd,
  onEdit,
  onDelete,
  onToggle,
  coupons,
  loading,
  page,
  pageSize,
  total,
  onPageChange,
}) => {
  const columns: ColumnsType<CouponResponse> = [
    {
      title: "",
      key: "delete",
      width: 50,
      fixed: "left" as const,
      render: (record: CouponResponse) => (
        <Button
          type="text"
          icon={<DeleteOutlined style={{ color: "#ff4d4f" }} />}
          className="delete-button"
          style={{ visibility: "hidden" }}
          onClick={() => onDelete(record.id)}
        />
      ),
    },
    { title: "ID", dataIndex: "id", key: "id", width: 80 },
    { title: "Name", dataIndex: "name", key: "name", width: 180 },
    { title: "Code", dataIndex: "code", key: "code", width: 120 },
    {
      title: "Discount (%)",
      dataIndex: "discountValue",
      key: "discountValue",
      align: "center",
    },
    {
      title: "Expires",
      dataIndex: "expirationDate",
      key: "expirationDate",
      render: (d) => (d ? new Date(d).toLocaleDateString() : "-"),
    },
    {
      title: "Used",
      dataIndex: "usageCount",
      key: "usageCount",
      align: "center",
    },
    {
      title: "Limit",
      dataIndex: "usageLimit",
      key: "usageLimit",
      align: "center",
      render: (l) => l ?? "∞",
    },
    {
      title: "Status",
      dataIndex: "status",
      key: "status",
      align: "center",
      render: (_, r) => (
        <Switch
          checked={r.status}
          checkedChildren="ACTIVE"
          unCheckedChildren="INACTIVE"
          onChange={() => onToggle(r.id)}
        />
      ),
    },
    {
      title: "Action",
      key: "action",
      width: 120,
      align: "center",
      render: (_, r) => (
        <Button type="text" icon={<CiEdit />} onClick={() => onEdit(r.id)}>
          Edit
        </Button>
      ),
    },
  ];

  return (
    <>
      <div
        style={{
          display: "flex",
          justifyContent: "space-between",
          marginBottom: 16,
        }}
      >
        <Search
          placeholder="Search coupons..."
          onSearch={onSearch}
          style={{ width: 300 }}
          allowClear
        />
        <Button type="primary" icon={<PlusOutlined />} onClick={onAdd}>
          Add Coupon
        </Button>
      </div>
      <Tabs
        activeKey={activeTab}
        onChange={onTabChange}
        style={{ background: "#fff", padding: 16 }}
      >
        <TabPane tab="All" key="all"></TabPane>
        <TabPane tab="Available" key="available"></TabPane>
        <TabPane tab="Unavailable" key="unavailable"></TabPane>
      </Tabs>
      <Table
        columns={columns}
        dataSource={coupons}
        loading={loading}
        rowKey="id"
        pagination={{
          current: page,
          pageSize,
          total,
          onChange: onPageChange,
          showSizeChanger: true,
        }}
        scroll={{ x: 1000 }}
        bordered
      />
    </>
  );
};
export default CouponTable;
