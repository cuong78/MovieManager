import React from "react";
import { Button, Input } from "antd";
import { PlusOutlined } from "@ant-design/icons";
import { CiEdit } from "react-icons/ci";
import ManageTable from "../ManageTable.tsx";
import { ColumnsType } from "antd/es/table";
import { PermissionResponse } from "../../interfaces/index.ts";

const { Search } = Input;

type Props = {
  permissions: PermissionResponse[];
  loading: boolean;
  currentPage: number;
  total: number;
  searchKeyword: string;
  onSearch: (val: string) => void;
  onPageChange: (page: number) => void;
  onAdd: () => void;
  onEdit: (perm: PermissionResponse) => void;
};

const PermissionTable: React.FC<Props> = ({
  permissions,
  loading,
  currentPage,
  total,
  searchKeyword,
  onSearch,
  onPageChange,
  onAdd,
  onEdit,
}) => {
  const columns: ColumnsType<PermissionResponse> = [
    {
      title: "",
      key: "delete",
      width: 50,
      fixed: "left",
      render: () => <></>,
    },
    {
      title: "Permission Name",
      dataIndex: "name",
      key: "name",
    },
    {
      title: "Description",
      dataIndex: "description",
      key: "description",
    },
    {
      title: "Created At",
      dataIndex: "createdAt",
      key: "createdAt",
      render: (date: string) => new Date(date).toLocaleDateString("vi-VN"),
    },
    {
      title: "Action",
      key: "action",
      render: (_: any, record: PermissionResponse) => (
        <Button
          type="text"
          icon={<CiEdit style={{ color: "#ffcd4d" }} />}
          className="edit-button"
          onClick={() => onEdit(record)}
        >
          Edit
        </Button>
      ),
    },
  ];

  return (
    <div>
      <div
        style={{
          display: "flex",
          justifyContent: "space-between",
          paddingBottom: "20px",
        }}
      >
        <Search
          placeholder="Find permission..."
          value={searchKeyword}
          onSearch={onSearch}
          onChange={(e) => onSearch(e.target.value)}
          style={{ width: 300 }}
          allowClear
        />
        <Button type="primary" icon={<PlusOutlined />} onClick={onAdd}>
          Add Permission
        </Button>
      </div>
      <ManageTable
        columns={columns}
        filteredList={permissions}
        loading={loading}
        currentPage={currentPage}
        total={total}
        handlePageChange={onPageChange}
      />
    </div>
  );
};

export default PermissionTable;
