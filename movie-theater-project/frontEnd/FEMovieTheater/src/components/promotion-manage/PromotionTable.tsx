import React from "react";
import { Tabs, Button, Switch, Input, Typography } from "antd";
import ManageTable from "../ManageTable";
import { ColumnsType } from "antd/es/table";
import { PromotionResponse } from "../../interfaces/index";
import { IoDocumentTextOutline } from "react-icons/io5";
import { CiEdit } from "react-icons/ci";

const { TabPane } = Tabs;
const { Search } = Input;
const { Text: AntdText } = Typography;

type Props = {
  promotions: PromotionResponse[];
  loading: boolean;
  total: number;
  currentPage: number;
  activeTab: string;
  onTabChange: (key: string) => void;
  onSearch: (val: string) => void;
  onPageChange: (page: number) => void;
  onAdd: () => void;
  onEdit: (id: string) => void;
  onDetail: (id: string) => void;
  onToggleStatus: (id: string) => void;
};

const PromotionTable: React.FC<Props> = ({
  promotions,
  loading,
  total,
  currentPage,
  activeTab,
  onTabChange,
  onSearch,
  onPageChange,
  onAdd,
  onEdit,
  onDetail,
  onToggleStatus,
}) => {
  const columns: ColumnsType<PromotionResponse> = [
    {
      title: "Title",
      dataIndex: "title",
      key: "title",
      render: (text: string) => <AntdText strong>{text}</AntdText>,
      sorter: (a, b) => a.title.localeCompare(b.title),
    },
    {
      title: "Discount",
      dataIndex: "discountValue",
      key: "discountValue",
      render: (value: number) => `${value} %`,
      sorter: (a, b) => a.discountValue - b.discountValue,
    },
    {
      title: "Start Date",
      dataIndex: "startDate",
      key: "startDate",
      render: (d) => new Date(d).toLocaleDateString(),
    },
    {
      title: "End Date",
      dataIndex: "endDate",
      key: "endDate",
      render: (d) => new Date(d).toLocaleDateString(),
    },
    {
      title: "Status",
      key: "status",
      render: (_, rec) => (
        <Switch
          checked={rec.status}
          checkedChildren="ACTIVE"
          unCheckedChildren="INACTIVE"
          onChange={() => onToggleStatus(rec.promotionId.toString())}
        />
      ),
    },
    {
      title: "Action",
      key: "action",
      render: (record: PromotionResponse) => (
        <>
          <Button
            type="text"
            icon={<IoDocumentTextOutline style={{ color: "#53ff4d" }} />}
            className="detail-button"
            onClick={() => onDetail(record.promotionId.toString())}
          >
            Detail
          </Button>
          <Button
            type="text"
            icon={<CiEdit style={{ color: "#ffcd4d" }} />}
            className="edit-button"
            onClick={() => onEdit(record.promotionId.toString())}
          >
            Edit
          </Button>
        </>
      ),
    },
  ];

  return (
    <>
      <div
        style={{
          display: "flex",
          justifyContent: "space-between",
          paddingBottom: "20px",
        }}
      >
        <Search
          placeholder="Find promotion..."
          onSearch={onSearch}
          style={{ width: 300 }}
          allowClear
        />
        <Button type="primary" onClick={onAdd}>
          Add Promotion
        </Button>
      </div>
      <Tabs
        activeKey={activeTab}
        onChange={onTabChange}
        style={{ marginBottom: 16 }}
      >
        <TabPane tab="All" key="all" />
        <TabPane tab="Available" key="available" />
        <TabPane tab="Unavailable" key="unavailable" />
      </Tabs>
      <ManageTable
        columns={columns}
        filteredList={promotions}
        loading={loading}
        currentPage={currentPage}
        total={total}
        handlePageChange={onPageChange}
      />
    </>
  );
};
export default PromotionTable;
