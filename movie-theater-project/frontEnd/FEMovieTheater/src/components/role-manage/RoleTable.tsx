import React from "react";
import { Button, Input, Tag } from "antd";
import { DeleteOutlined, PlusOutlined } from "@ant-design/icons";
import { CiEdit } from "react-icons/ci";
import ManageTable from "../ManageTable.tsx";
import { RoleResponse } from "../../interfaces/index.ts";
const { Search } = Input;

type RoleTableProps = {
  roles: RoleResponse[];
  loading: boolean;
  currentPage: number;
  total: number;
  searchKeyword: string;
  onSearch: (val: string) => void;
  onPageChange: (page: number) => void;
  onAdd: () => void;
  onEdit: (role: RoleResponse) => void;
  onDelete: (role: RoleResponse) => void;
};

const RoleTable: React.FC<RoleTableProps> = ({
  roles,
  loading,
  currentPage,
  total,
  searchKeyword,
  onSearch,
  onPageChange,
  onAdd,
  onEdit,
  onDelete,
}) => {
  const columns = [
    {
      title: "",
      key: "delete",
      width: 50,
      fixed: "left" as const,
      render: (record: RoleResponse) => (
        <Button
          type="text"
          icon={<DeleteOutlined style={{ color: "#ff4d4f" }} />}
          className="delete-button"
          style={{ visibility: "hidden" }}
          onClick={() => onDelete(record)}
        />
      ),
    },
    { title: "Role Name", dataIndex: "name", key: "name" },
    { title: "Description", dataIndex: "description", key: "description" },
    {
      title: "Permissions",
      dataIndex: "permissions",
      key: "permissions",
      render: (perms: string[]) => (
        <>
          {perms.map((p) => (
            <Tag key={p}>{p}</Tag>
          ))}
        </>
      ),
    },
    {
      title: "Action",
      key: "action",
      render: (_: any, record: RoleResponse) => (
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
          placeholder="Find role..."
          onSearch={onSearch}
          onChange={(e) => onSearch(e.target.value)}
          value={searchKeyword}
          style={{ width: 300 }}
          allowClear
        />
        <Button type="primary" icon={<PlusOutlined />} onClick={onAdd}>
          Add Role
        </Button>
      </div>
      <ManageTable
        columns={columns}
        filteredList={roles}
        loading={loading}
        currentPage={currentPage}
        total={total}
        handlePageChange={onPageChange}
      />
    </div>
  );
};

export default RoleTable;
