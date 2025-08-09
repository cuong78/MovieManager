import React, { useEffect, useState } from "react";
import { Button, Input, Typography } from "antd";
import ManageTable from "../ManageTable";
import { ColumnsType } from "antd/es/table";
import { MovieResponse } from "../../interfaces/index";
import { CiEdit } from "react-icons/ci";
import { IoDocumentTextOutline } from "react-icons/io5";
import { DeleteOutlined } from "@ant-design/icons";

const { Search } = Input;
const { Text: AntdText } = Typography;

type Props = {
  movies: MovieResponse[];
  loading: boolean;
  total: number;
  currentPage: number;
  onSearch: (val: string) => void;
  onPageChange: (page: number) => void;
  onAdd: () => void;
  onEdit: (id: string) => void;
  onDetail: (id: string) => void;
  onDelete: (movieId: string) => void;
};

const MovieTable: React.FC<Props> = ({
  movies,
  loading,
  total,
  currentPage,
  onSearch,
  onPageChange,
  onAdd,
  onEdit,
  onDetail,
  onDelete,
}) => {
  const [data, setData] = useState(movies);

  useEffect(() => {
    setData(movies);
  }, [movies]);

  const columns: ColumnsType<MovieResponse> = [
    {
      title: "",
      key: "delete",
      width: 50,
      fixed: "left",
      render: (record: MovieResponse) => (
        <Button
          type="text"
          icon={<DeleteOutlined style={{ color: "#ff4d4f" }} />}
          className="delete-button"
          style={{ visibility: "hidden" }}
          onClick={() => onDelete(record.movieId)}
        />
      ),
    },
    {
      title: "Title",
      dataIndex: "title",
      key: "title",
      width: 200,
      fixed: "left",
      render: (text: string) => <AntdText strong>{text}</AntdText>,
      sorter: (a, b) => a.title.localeCompare(b.title),
    },
    {
      title: "Release Date",
      dataIndex: "releaseDate",
      key: "releaseDate",
      width: 150,
      render: (date: Date) => new Date(date).toLocaleDateString(),
      sorter: (a, b) =>
        new Date(a.releaseDate).getTime() - new Date(b.releaseDate).getTime(),
    },
    {
      title: "Duration",
      dataIndex: "runningTime",
      key: "runningTime",
      width: 120,
      align: "center",
      render: (minutes: number) =>
        `${Math.floor(minutes / 60)}h ${minutes % 60}m`,
      // sorter: (a, b) => a.runningTime - b.runningTime,
    },
    {
      title: "Production Company",
      dataIndex: "productionCompany",
      key: "productionCompany",
      width: 200,
      sorter: (a, b) => a.productionCompany.localeCompare(b.productionCompany),
    },
    {
      title: "Version",
      dataIndex: "version",
      key: "version",
      width: 100,
      align: "center",
      // sorter: (a, b) => a.version - b.version,
    },
    {
      title: "Purchase Price",
      dataIndex: "purchasePrice",
      key: "purchasePrice",
      width: 120,
      align: "right",
      render: (price: number) => price?.toLocaleString("vi-VN") + " đ",
    },
    {
      title: "Purchase Date",
      dataIndex: "purchaseDate",
      key: "purchaseDate",
      width: 130,
      render: (date: string) => new Date(date).toLocaleDateString("vi-VN"),
    },
    {
      title: "Action",
      key: "action",
      width: 200,
      fixed: "right",
      render: (record: MovieResponse) => (
        <>
          <Button
            type="text"
            icon={<IoDocumentTextOutline style={{ color: "#53ff4d" }} />}
            className="detail-button"
            onClick={() => onDetail(record.movieId)}
          >
            Detail
          </Button>
          <Button
            type="text"
            icon={<CiEdit style={{ color: "#ffcd4d" }} />}
            className="edit-button"
            onClick={() => {
              onEdit(record.movieId);
            }}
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
          placeholder="Find movie..."
          onSearch={onSearch}
          style={{ width: 300 }}
          allowClear
        />
        <Button type="primary" onClick={onAdd}>
          Add Movie
        </Button>
      </div>
      <ManageTable
        columns={columns}
        filteredList={data}
        loading={loading}
        currentPage={currentPage}
        total={total}
        handlePageChange={onPageChange}
      />
    </>
  );
};

export default MovieTable;
