import React from "react";
import { Button, Input, Tag, Space, Typography } from "antd";
import ManageTable from "../ManageTable";
import { CiEdit } from "react-icons/ci";
import { DeleteOutlined } from "@ant-design/icons";
import { ColumnsType } from "antd/es/table";
import { EmployeeResponse } from "../../interfaces/index";
import { IoDocumentTextOutline } from "react-icons/io5";

const { Text: AntdText } = Typography;

type Props = {
  data: EmployeeResponse[];
  loading: boolean;
  onSearch: (val: string) => void;
  onAdd: () => void;
  onEdit: (id: string) => void;
  onDetail: (id: string) => void;
  onDelete: (id: string) => void;
};

const EmployeeTable: React.FC<Props> = ({
  data,
  loading,
  onSearch,
  onAdd,
  onEdit,
  onDetail,
  onDelete,
}) => {
  const columns: ColumnsType<EmployeeResponse> = [
    {
      title: "",
      key: "delete",
      width: 50,
      fixed: "left",
      render: (record) => (
        <Button
          type="text"
          icon={<DeleteOutlined style={{ color: "#ff4d4f" }} />}
          className="delete-button"
          style={{ visibility: "hidden" }}
          onClick={() => onDelete(record.userId)}
        />
      ),
    },
    {
      title: "ID",
      dataIndex: "userId",
      key: "userId",
      width: 80,
      fixed: "left",
      render: (text) => <AntdText>{text}</AntdText>,
    },
    {
      title: "Full Name",
      dataIndex: "fullName",
      key: "fullName",
      width: 200,
      fixed: "left",
      render: (text) => <AntdText strong>{text}</AntdText>,
      sorter: (a, b) => a.fullName.localeCompare(b.fullName),
    },
    {
      title: "Email",
      dataIndex: "email",
      key: "email",
      width: 200,
      sorter: (a, b) => a.email.localeCompare(b.email),
    },
    {
      title: "Phone",
      dataIndex: "phoneNumber",
      key: "phoneNumber",
      width: 150,
    },
    {
      title: "Identity Card",
      dataIndex: "identityCard",
      key: "identityCard",
      width: 150,
    },
    { title: "Address", dataIndex: "address", key: "address", width: 250 },
    {
      title: "Role",
      dataIndex: "role",
      key: "role",
      width: 120,
      render: (role) => (
        <Tag
          color={
            role === "ADMIN" ? "red" : role === "EMPLOYEE" ? "blue" : "green"
          }
        >
          {role || "EMPLOYEE"}
        </Tag>
      ),
      sorter: (a, b) => (a.role || "").localeCompare(b.role || ""),
    },
    {
      title: "Status",
      dataIndex: "status",
      key: "status",
      width: 120,
      render: (status) => (
        <Tag color={status === "ACTIVE" ? "green" : "red"}>
          {status || "ACTIVE"}
        </Tag>
      ),
      sorter: (a, b) => (a.status || "").localeCompare(b.status || ""),
    },
    {
      title: "Action",
      key: "action",
      width: 150,
      fixed: "right",
      render: (record: EmployeeResponse) => (
        <Space size="middle">
          <Button
            type="text"
            icon={<IoDocumentTextOutline style={{ color: "#53ff4d" }} />}
            className="detail-button"
            onClick={() => onDetail(record.userId)}
          >
            Detail
          </Button>
          <Button
            type="text"
            icon={<CiEdit style={{ color: "#ffcd4d" }} />}
            className="edit-button"
            onClick={() => onEdit(record.userId)}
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
        style={{
          display: "flex",
          justifyContent: "space-between",
          paddingBottom: "20px",
        }}
      >
        <Input.Search
          placeholder="Find employee..."
          onSearch={onSearch}
          allowClear
          style={{ width: 300 }}
        />
        <Button type="primary" onClick={onAdd}>
          Add Employee
        </Button>
      </div>
      <ManageTable columns={columns} filteredList={data} loading={loading} />
    </>
  );
};

export default EmployeeTable;
