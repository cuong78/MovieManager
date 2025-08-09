import React from "react";
import { Table, Button, Tag, Input, Space } from "antd";
import type { ColumnsType } from "antd/es/table";
import { CinemaRoomResponse } from "../../interfaces/index";
import { PlusOutlined } from "@ant-design/icons";
import { CiEdit } from "react-icons/ci";
import { IoDocumentTextOutline } from "react-icons/io5";
const { Search } = Input;

type Props = {
  data: CinemaRoomResponse[];
  loading: boolean;
  page: number;
  totalPages: number;
  onSearch: (val: string) => void;
  onPageChange: (p: number) => void;
  onViewDetail: (id: string) => void;
  onAdd: () => void;
  onEdit: (id: string) => void;
  // onSeat: (id: string) => void;
};

const CinemaRoomTable: React.FC<Props> = ({
  data,
  loading,
  page,
  totalPages,
  onSearch,
  onPageChange,
  onViewDetail,
  onAdd,
  onEdit,
  // onSeat,
}) => {
  const columns: ColumnsType<CinemaRoomResponse> = [
    {
      title: "Room Name",
      dataIndex: "roomName",
      key: "roomName",
      sorter: (a, b) => a.roomName.localeCompare(b.roomName),
    },
    { title: "Rows", dataIndex: "seatHang", key: "seatHang" },
    { title: "Columns", dataIndex: "seatCot", key: "seatCot" },
    {
      title: "Screen Type",
      dataIndex: "screenType",
      key: "screenType",
      render: (t) => <Tag>{t}</Tag>,
    },
    { title: "Total Seats", dataIndex: "totalSeats", key: "totalSeats" },
    { title: "VIP", dataIndex: "totalVipSeats", key: "totalVipSeats" },
    { title: "Normal", dataIndex: "totalNormalSeats", key: "totalNormalSeats" },
    {
      title: "Action",
      key: "action",
      render: (_, record: CinemaRoomResponse) => (
        <Space>
          <Button
            type="text"
            icon={<IoDocumentTextOutline style={{ color: "#53ff4d" }} />}
            className="detail-button"
            onClick={() => onViewDetail(record.id)}
          >
            Detail
          </Button>
          <Button
            type="text"
            icon={<CiEdit style={{ color: "#ffcd4d" }} />}
            className="edit-button"
            onClick={() => {
              onEdit(record.id);
            }}
          >
            Edit
          </Button>
          {/* <Button
            type="text"
            icon={<CiEdit style={{ color: "#50ff84ff" }} />}
            className="edit-button"
            onClick={() => {
              onSeat(record.id);
            }}
          >
            Seat
          </Button> */}
        </Space>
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
          placeholder="Search room..."
          onSearch={onSearch}
          style={{ width: 300 }}
          allowClear
        />
        <Button type="primary" icon={<PlusOutlined />} onClick={onAdd}>
          Add Room
        </Button>
      </div>
      <Table
        columns={columns}
        dataSource={data}
        loading={loading}
        rowKey="id"
        pagination={{
          current: page,
          total: totalPages * 10,
          onChange: onPageChange,
        }}
      />
    </>
  );
};

export default CinemaRoomTable;
