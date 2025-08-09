import { ColumnsType } from "antd/es/table";
import {
  UserResponse,
  CustomerDetailedResponse,
  FilterDetailedResponse,
} from "../../interfaces/modules/user.ts";
import { Typography, Tag, Button } from "antd";
import { useAuthContext } from "../../context/AuthContext.tsx";
import { EyeOutlined } from "@ant-design/icons";
import ManageTable from "../ManageTable.tsx";
import { CiEdit, CiTrash } from "react-icons/ci";

const { Text: AntdText } = Typography;

interface Props {
  data: UserResponse[] | CustomerDetailedResponse[];
  loading: boolean;
  currentPage: number;
  total: number;
  isFilter: boolean;
  filteredCustomers: FilterDetailedResponse | null;
  onPageChange: (page: number) => void;
  onViewDetail: (user: UserResponse) => void;
  onAssignRole: (userId: string) => void;
  onRemoveRole: (userId: string, roles: string[]) => void;
  onAdjustLoyalty: (userId: string) => void;
}

const UserTable: React.FC<Props> = ({
  data,
  loading,
  currentPage,
  total,
  isFilter,
  filteredCustomers,
  onPageChange,
  onViewDetail,
  onAssignRole,
  onRemoveRole,
  onAdjustLoyalty,
}) => {
  const { user } = useAuthContext();

  const columns: ColumnsType<UserResponse | CustomerDetailedResponse> = [
    {
      title: "Username",
      dataIndex: "username",
      key: "username",
      width: 150,
      ellipsis: true,
      fixed: "left",
      render: (text: string) => <AntdText strong>{text}</AntdText>,
      sorter: (a, b) => a.username.localeCompare(b.username),
    },
    {
      title: "Full Name",
      dataIndex: "fullName",
      key: "fullName",
      ellipsis: true,
      width: 200,
      sorter: (a, b) => a.fullName.localeCompare(b.fullName),
    },
    {
      title: "Email",
      dataIndex: "email",
      key: "email",
      width: 200,
      ellipsis: true,
      sorter: (a, b) => a.email.localeCompare(b.email),
    },
    {
      title: "Phone",
      dataIndex: "phone",
      key: "phone",
      width: 150,
      ellipsis: true,
    },
    {
      title: "Roles",
      dataIndex: "roles",
      key: "roles",
      width: 120,
      ellipsis: true,
      render: (roles: string[]) => (
        <>
          {roles && roles.length > 0 ? (
            <>
              {roles.map((role) => (
                <Tag
                  key={role}
                  color={
                    role === "ADMIN"
                      ? "red"
                      : role === "EMPLOYEE"
                      ? "blue"
                      : "green"
                  }
                >
                  {role}
                </Tag>
              ))}
            </>
          ) : (
            <Tag color="default">No roles</Tag>
          )}
        </>
      ),
      sorter: (a, b) => {
        const aRole = a.roles?.[0] || "";
        const bRole = b.roles?.[0] || "";
        return aRole.localeCompare(bRole);
      },
    },
    {
      title: "Status",
      dataIndex: "status",
      key: "status",
      width: 120,
      render: (status: string) => (
        <Tag color={status === "ACTIVE" ? "green" : "red"}>{status}</Tag>
      ),
      sorter: (a, b) => a.status.localeCompare(b.status),
    },
    {
      title: "Action",
      key: "action",
      width: 250,
      fixed: "right",
      render: (record: UserResponse) => {
        if (record.roles && record.roles.includes("ADMIN")) return null;
        if (record.username === user?.username) return null;
        return (
          <>
            <Button
              type="text"
              icon={<EyeOutlined style={{ color: "#1890ff" }} />}
              className="view-button"
              onClick={() => {
                if (isFilter && filteredCustomers) {
                  const customerDetail = filteredCustomers.content.find(
                    (c) => c.userId === record.userId
                  );
                  if (customerDetail) {
                    onViewDetail(customerDetail);
                  }
                } else {
                  onViewDetail(record);
                }
              }}
              style={{ marginRight: 8 }}
            >
              View Detail
            </Button>
            <Button
              type="text"
              icon={<CiEdit style={{ color: "#ffcd4d" }} />}
              className="edit-button"
              onClick={() => onAssignRole(record.userId)}
            >
              Assign Role
            </Button>
            {record.roles.includes("MEMBER") && (
              <Button
                type="text"
                icon={<CiEdit style={{ color: "#ffcd4d" }} />}
                onClick={() => onAdjustLoyalty(record.userId)}
              >
                Adjust Loyalty
              </Button>
            )}
            <Button
              type="text"
              icon={<CiTrash style={{ color: "#ff4d4f" }} />}
              className="remove-button"
              onClick={() => onRemoveRole(record.userId, record.roles)}
              disabled={!record.roles || record.roles.length === 0}
            >
              Remove Role
            </Button>
          </>
        );
      },
    },
  ];

  return (
    <ManageTable
      columns={columns}
      filteredList={data}
      loading={loading}
      currentPage={currentPage}
      total={total}
      handlePageChange={onPageChange}
    />
  );
};

export default UserTable;
