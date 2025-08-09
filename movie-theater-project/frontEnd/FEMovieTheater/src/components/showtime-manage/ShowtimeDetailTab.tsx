import React from "react";
import { Button, DatePicker, Input, Popconfirm, Table, Space } from "antd";
import { ColumnsType } from "antd/es/table";
import { ShowTimeDetailResponse } from "../../interfaces/index";
import { DeleteOutlined, PlusOutlined } from "@ant-design/icons";
import { CiEdit } from "react-icons/ci";

const { Search } = Input;

interface Props {
  data: ShowTimeDetailResponse[];
  loading: boolean;
  filters: {
    detailKw: string;
    movieId: string;
    roomId: string;
    date: string | null;
  };
  onFilterChange: (field: keyof Props["filters"], val: any) => void;
  onFetchBy: (type: "movie" | "room" | "date" | "roomDate") => void;
  onAdd: () => void;
  onEdit: (id: string) => void;
  onDelete: (id: string) => void;
}

const ShowtimeDetailTab: React.FC<Props> = ({
  data,
  loading,
  filters,
  onFilterChange,
  onFetchBy,
  onAdd,
  onEdit,
  onDelete,
}) => {
  const columns: ColumnsType<ShowTimeDetailResponse> = [
    {
      title: "",
      key: "delete",
      width: 50,
      fixed: "left",
      render: (record) => (
        <Popconfirm
          title="Xác nhận xóa chi tiết suất chiếu này?"
          onConfirm={() => onDelete(record.showtimeDetailId)}
        >
          <Button
            type="text"
            icon={<DeleteOutlined style={{ color: "#ff4d4f" }} />}
            className="delete-button"
            style={{ visibility: "hidden" }}
          />
        </Popconfirm>
      ),
    },
    {
      title: "ID",
      dataIndex: "showtimeDetailId",
      key: "showtimeDetailId",
      width: 80,
    },
    {
      title: "Phòng chiếu",
      dataIndex: "roomName",
      key: "roomName",
      width: 120,
    },
    {
      title: "Phim",
      dataIndex: "movieTitle",
      key: "movieTitle",
      width: 180,
    },
    {
      title: "Giá gốc",
      dataIndex: "basePrice",
      key: "basePrice",
      width: 100,
      align: "center",
    },
    {
      title: "Ngày bắt đầu",
      dataIndex: "startTime",
      key: "startTime",
      width: 140,
      render: (date: Date) => new Date(date).toLocaleString(),
    },
    {
      title: "Ngày kết thúc",
      dataIndex: "endTime",
      key: "endTime",
      width: 140,
      render: (date: Date) => new Date(date).toLocaleString(),
    },
    {
      title: "Số ghế trống",
      dataIndex: "availableSeats",
      key: "availableSeats",
      width: 100,
      align: "center",
    },
    {
      title: "Hành động",
      key: "action",
      width: 120,
      align: "center",
      render: (_, record) => (
        <Space>
          <Button
            type="text"
            icon={<CiEdit style={{ color: "#ffcd4d" }} />}
            className="edit-button"
            onClick={() => onEdit(record.showtimeDetailId.toString())}
          >
            Edit
          </Button>
        </Space>
      ),
    },
  ];

  return (
    <>
      <div
        style={{ marginBottom: 16, display: "flex", flexWrap: "wrap", gap: 8 }}
      >
        <Search
          placeholder="Tìm..."
          onSearch={(v) => onFilterChange("detailKw", v)}
          style={{ width: 200 }}
        />
        <Input
          placeholder="movieId"
          value={filters.movieId}
          onChange={(e) => onFilterChange("movieId", e.target.value)}
          style={{ width: 120 }}
        />
        <Button onClick={() => onFetchBy("movie")}>By Movie</Button>
        <Input
          placeholder="roomId"
          value={filters.roomId}
          onChange={(e) => onFilterChange("roomId", e.target.value)}
          style={{ width: 120 }}
        />
        <Button onClick={() => onFetchBy("room")}>By Room</Button>
        <DatePicker
          onChange={(d) =>
            onFilterChange("date", d ? d.format("YYYY-MM-DD") : null)
          }
        />
        <Button onClick={() => onFetchBy("date")}>By Date</Button>
        <Button onClick={() => onFetchBy("roomDate")}>Room+Date</Button>
        <Button type="primary" icon={<PlusOutlined />} onClick={onAdd}>
          Add Detail
        </Button>
      </div>
      <Table
        columns={columns}
        dataSource={data}
        loading={loading}
        rowKey="showtimeDetailId"
        pagination={{ pageSize: 10 }}
        scroll={{ x: 1000 }}
      />
    </>
  );
};

export default ShowtimeDetailTab;
