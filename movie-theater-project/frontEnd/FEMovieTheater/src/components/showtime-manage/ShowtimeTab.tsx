import React from "react";
import { Button, Input, Popconfirm, Table, Typography } from "antd";
import { ColumnsType } from "antd/es/table";
import { ShowtimeResponse } from "../../interfaces/index";
import { DeleteOutlined, PlusOutlined } from "@ant-design/icons";

const { Search } = Input;

interface Props {
  data: ShowtimeResponse[];
  loading: boolean;
  onSearch: (kw: string) => void;
  onDelete: (id: number) => void;
  onAdd: () => void;
}

const { Text: AntdText } = Typography;

const ShowtimeTab: React.FC<Props> = ({
  data,
  loading,
  onSearch,
  onDelete,
  onAdd,
}) => {
  const columns: ColumnsType<ShowtimeResponse> = [
    {
      title: "",
      key: "delete",
      width: 50,
      fixed: "left",
      render: (record) => (
        <Popconfirm
          title="Xác nhận xóa showtime này?"
          onConfirm={() => onDelete(record.showtimeId)}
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
      title: "Movie Title",
      dataIndex: "movieTitle",
      key: "movieTitle",
      width: 180,
      fixed: "left",
      render: (text: string) => <AntdText strong>{text}</AntdText>,
    },
    {
      title: "Cinema Room",
      dataIndex: "cinemaRoomName",
      key: "cinemaRoomName",
      width: 150,
    },
    {
      title: "Movie ID",
      dataIndex: "movieId",
      key: "movieId",
      width: 100,
    },
    {
      title: "Room ID",
      dataIndex: "cinemaRoomId",
      key: "cinemaRoomId",
      width: 100,
    },
  ];

  return (
    <>
      <div
        style={{
          marginBottom: 16,
          display: "flex",
          justifyContent: "space-between",
        }}
      >
        <Search
          placeholder="Tìm showtime..."
          onSearch={onSearch}
          style={{ width: 300 }}
          allowClear
        />
        <Button type="primary" icon={<PlusOutlined />} onClick={onAdd}>
          Add Showtime
        </Button>
      </div>
      <Table
        columns={columns}
        dataSource={data}
        loading={loading}
        rowKey="showtimeId"
        pagination={{ pageSize: 10 }}
        scroll={{ x: 800 }}
      />
    </>
  );
};

export default ShowtimeTab;
