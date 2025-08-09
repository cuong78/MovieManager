import {
  Typography,
  Tag,
  Input,
  Button,
  Modal,
  Select,
  message,
  Form,
  Row,
  Col,
  Card,
  Descriptions,
} from "antd";
import { ColumnsType } from "antd/es/table";
import {
  UserResponse,
  CustomerFilterRequest,
  CustomerDetailedResponse,
} from "../../../interfaces/user.ts";
import React, { useEffect, useState } from "react";
import {
  useUserList,
  useFilterCustomers,
  useExportCustomers,
} from "../../../hooks/useUser.ts";
import ManageTable from "../ManageTable.tsx";
import { CiEdit, CiTrash } from "react-icons/ci";
import { EyeOutlined } from "@ant-design/icons";
import { DownloadOutlined, FilterOutlined } from "@ant-design/icons";
import { useRole } from "../../../hooks/useRole";
import Papa from "papaparse";

const { Text: AntdText } = Typography;
const { Search } = Input;

const UserManageList: React.FC = () => {
  const {
    fetchAllUsers,
    isLoading: loadUsers,
    users,
    totalPages,
  } = useUserList();
  const { roles, fetchAllRoles, assignRoleToUser, removeRoleFromUser } =
    useRole();
  const {
    fetchFilteredCustomers,
    filteredCustomers,
    isLoading: loadFiltered,
  } = useFilterCustomers();
  const { exportCustomersToCSV, isLoading: loadExport } = useExportCustomers();
  const [filteredUsers, setFilteredUsers] = useState<
    UserResponse[] | null | undefined
  >([]);
  const [currentPage, setCurrentPage] = useState(1);
  const [searchKeyword, setSearchKeyword] = useState("");
  const [assignModalVisible, setAssignModalVisible] = useState(false);
  const [selectedUserId, setSelectedUserId] = useState<string | null>(null);
  const [selectedRole, setSelectedRole] = useState<string | null>(null);
  const [removeModalVisible, setRemoveModalVisible] = useState(false);
  const [removeUserId, setRemoveUserId] = useState<string | null>(null);
  const [removeRole, setRemoveRole] = useState<string | null>(null);
  const [filterForm] = Form.useForm();
  const [showFilterForm, setShowFilterForm] = useState(false);
  const [isFilterMode, setIsFilterMode] = useState(false);
  const [detailModalVisible, setDetailModalVisible] = useState(false);
  const [selectedCustomerDetail, setSelectedCustomerDetail] = useState<
    CustomerDetailedResponse | UserResponse | null
  >(null);

  const handlePageChange = (page: number) => {
    setCurrentPage(page);
    if (isFilterMode) {
      const filterData = filterForm.getFieldsValue();
      fetchFilteredCustomers({ ...filterData, page: page - 1, size: 10 });
    } else {
      fetchAllUsers(page - 1).then();
    }
  };

  const handleOpenEditModal = (userId: string) => {
    setSelectedUserId(userId);
    setAssignModalVisible(true);
    fetchAllRoles();
  };

  const handleAssignRole = async () => {
    if (selectedUserId && selectedRole) {
      const success = await assignRoleToUser(selectedUserId, selectedRole);
      if (success) {
        message.success("Gán role thành công!");
        setAssignModalVisible(false);
        setSelectedUserId(null);
        setSelectedRole(null);
        if (isFilterMode) {
          const filterData = filterForm.getFieldsValue();
          fetchFilteredCustomers({
            ...filterData,
            page: currentPage - 1,
            size: 10,
          });
        } else {
          fetchAllUsers(currentPage - 1);
        }
      } else {
        message.error("Gán role thất bại!");
      }
    }
  };

  const handleOpenRemoveModal = (userId: string, roles: string[]) => {
    setRemoveUserId(userId);
    setRemoveRole(null);
    setRemoveModalVisible(true);
  };

  const handleRemoveRoleConfirm = async () => {
    if (removeUserId && removeRole) {
      const success = await removeRoleFromUser(removeUserId, removeRole);
      if (success) {
        message.success("Xóa role khỏi user thành công!");
        setRemoveModalVisible(false);
        setRemoveUserId(null);
        setRemoveRole(null);
        if (isFilterMode) {
          const filterData = filterForm.getFieldsValue();
          fetchFilteredCustomers({
            ...filterData,
            page: currentPage - 1,
            size: 10,
          });
        } else {
          fetchAllUsers(currentPage - 1);
        }
      } else {
        message.error("Xóa role khỏi user thất bại!");
      }
    }
  };

  const handleFilter = async (values: CustomerFilterRequest) => {
    setIsFilterMode(true);
    setCurrentPage(1);

    const cleanedValues = Object.fromEntries(
      Object.entries(values).filter(([, v]) => v !== "" && v !== undefined)
    );

    await fetchFilteredCustomers({
      ...cleanedValues,
      page: 0,
      size: 10,
    });
  };

  const handleResetFilter = () => {
    filterForm.resetFields();
    setIsFilterMode(false);
    setCurrentPage(1);
    fetchAllUsers(0);
  };

  const handleExportCSV = () => {
    if (!displayData || displayData.length === 0) {
      message.warning("Không có dữ liệu để export!");
      return;
    }
    // Chuyển đổi dữ liệu sang dạng phù hợp cho CSV
    const csvData = displayData.map((user) => ({
      Username: user.username,
      "Full Name": user.fullName,
      Email: user.email,
      Phone: user.phone,
      Roles: user.roles?.join(", ") ?? "",
      Status: user.status,
    }));
    const csv = Papa.unparse(csvData);
    const blob = new Blob([csv], { type: "text/csv;charset=utf-8;" });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.setAttribute("download", "users.csv");
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    URL.revokeObjectURL(url);
    message.success("Export CSV thành công!");
  };

  const handleViewDetail = (
    customer: CustomerDetailedResponse | UserResponse
  ) => {
    setSelectedCustomerDetail(customer);
    setDetailModalVisible(true);
  };

  const formatCurrency = (amount: number) => {
    return new Intl.NumberFormat("vi-VN", {
      style: "currency",
      currency: "VND",
    }).format(amount);
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString("vi-VN");
  };

  const columns: ColumnsType<UserResponse> = [
    {
      title: "Username",
      dataIndex: "username",
      key: "username",
      width: 150,
      fixed: "left",
      render: (text: string) => <AntdText strong>{text}</AntdText>,
      sorter: (a, b) => a.username.localeCompare(b.username),
    },
    {
      title: "Full Name",
      dataIndex: "fullName",
      key: "fullName",
      width: 200,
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
      dataIndex: "phone",
      key: "phone",
      width: 150,
    },
    {
      title: "Roles",
      dataIndex: "roles",
      key: "roles",
      width: 120,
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
        // Ẩn nút nếu user là admin
        if (record.roles && record.roles.includes("ADMIN")) return null;
        return (
          <>
            <Button
              type="text"
              icon={<EyeOutlined style={{ color: "#1890ff" }} />}
              className="view-button"
              onClick={() => {
                // Tìm customer detail tương ứng nếu đang ở filter mode
                if (isFilterMode && filteredCustomers) {
                  const customerDetail = filteredCustomers.content.find(
                    (c) => c.userId === record.userId
                  );
                  if (customerDetail) {
                    handleViewDetail(customerDetail);
                  }
                } else {
                  handleViewDetail(record);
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
              onClick={() => handleOpenEditModal(record.userId)}
            >
              Assign Role
            </Button>
            <Button
              type="text"
              icon={<CiTrash style={{ color: "#ff4d4f" }} />}
              className="remove-button"
              onClick={() => handleOpenRemoveModal(record.userId, record.roles)}
              disabled={!record.roles || record.roles.length === 0}
            >
              Remove Role
            </Button>
          </>
        );
      },
    },
  ];

  useEffect(() => {
    fetchAllUsers(0).then();
  }, []);

  useEffect(() => {
    if (!searchKeyword) {
      setFilteredUsers(users);
    } else {
      setFilteredUsers(
        users?.filter(
          (user) =>
            user.fullName
              ?.toLowerCase()
              .includes(searchKeyword.toLowerCase()) ||
            user.email?.toLowerCase().includes(searchKeyword.toLowerCase())
        )
      );
    }
  }, [users, searchKeyword]);

  // Chuyển đổi CustomerDetailedResponse sang UserResponse cho table
  const convertToUserResponse = (
    customers: CustomerDetailedResponse[]
  ): UserResponse[] => {
    return customers.map((customer) => ({
      userId: customer.userId,
      username: customer.username,
      email: customer.email,
      fullName: customer.fullName,
      phone: customer.phone,
      status: customer.status,
      roles: customer.roles || [], // Lấy roles từ CustomerDetailedResponse
      identity_Card: customer.identityCard || "",
      address: customer.address || "",
      dateOfBirth: customer.dateOfBirth || "",
    }));
  };

  const displayData =
    isFilterMode && filteredCustomers
      ? convertToUserResponse(filteredCustomers.content)
      : filteredUsers;

  const displayTotalPages =
    isFilterMode && filteredCustomers
      ? filteredCustomers.totalPages
      : totalPages;

  return (
    <>
      <div
        style={{
          marginBottom: 16,
          display: "flex",
          justifyContent: "space-between",
          alignItems: "center",
        }}
      >
        <div style={{ display: "flex", gap: 8, alignItems: "center" }}>
          <Search
            placeholder="Tìm kiếm người dùng..."
            onSearch={(value) => setSearchKeyword(value)}
            style={{ width: 300 }}
            allowClear
            disabled={isFilterMode}
          />
          <Button
            type="primary"
            icon={<FilterOutlined />}
            onClick={() => setShowFilterForm(!showFilterForm)}
            style={{ marginLeft: 8 }}
          >
            {showFilterForm ? "Ẩn Filter" : "Hiện Filter"}
          </Button>
          <Button
            type="default"
            icon={<DownloadOutlined />}
            onClick={handleExportCSV}
            loading={loadExport}
            style={{ marginLeft: 8 }}
          >
            Export CSV
          </Button>
        </div>
      </div>

      {showFilterForm && (
        <Card style={{ marginBottom: 16 }}>
          <Form form={filterForm} onFinish={handleFilter} layout="vertical">
            <Row gutter={16}>
              <Col span={6}>
                <Form.Item name="keyword" label="Từ khóa (Tên, Email, SĐT)">
                  <Input placeholder="Nhập từ khóa..." />
                </Form.Item>
              </Col>
              <Col span={6}>
                <Form.Item name="loyaltyTier" label="Hạng thành viên">
                  <Input placeholder="Nhập hạng thành viên..." />
                </Form.Item>
              </Col>
              <Col span={6}>
                <Form.Item name="minBookingCount" label="Số lần đặt tối thiểu">
                  <Input type="number" min={0} placeholder="Tối thiểu..." />
                </Form.Item>
              </Col>
              <Col span={6}>
                <Form.Item name="maxBookingCount" label="Số lần đặt tối đa">
                  <Input type="number" min={0} placeholder="Tối đa..." />
                </Form.Item>
              </Col>
            </Row>
            <Row gutter={16}>
              <Col span={6}>
                <Form.Item
                  name="minTotalSpending"
                  label="Tổng chi tiêu tối thiểu"
                >
                  <Input type="number" min={0} placeholder="Tối thiểu..." />
                </Form.Item>
              </Col>
              <Col span={6}>
                <Form.Item name="maxTotalSpending" label="Tổng chi tiêu tối đa">
                  <Input type="number" min={0} placeholder="Tối đa..." />
                </Form.Item>
              </Col>
              <Col span={6}>
                <Form.Item name="sortBy" label="Sắp xếp theo">
                  <Select placeholder="Chọn trường">
                    <Select.Option value="bookingCount">
                      Số lần đặt
                    </Select.Option>
                    <Select.Option value="lastOrderDate">
                      Ngày đặt cuối
                    </Select.Option>
                    <Select.Option value="loyaltyTier">
                      Hạng thành viên
                    </Select.Option>
                  </Select>
                </Form.Item>
              </Col>
              <Col span={6}>
                <Form.Item name="sortDirection" label="Thứ tự">
                  <Select placeholder="Chọn thứ tự">
                    <Select.Option value="asc">Tăng dần</Select.Option>
                    <Select.Option value="desc">Giảm dần</Select.Option>
                  </Select>
                </Form.Item>
              </Col>
            </Row>
            <Row>
              <Col span={24} style={{ textAlign: "right" }}>
                <Button
                  type="default"
                  onClick={handleResetFilter}
                  style={{ marginRight: 8 }}
                >
                  Reset
                </Button>
                <Button type="primary" htmlType="submit" loading={loadFiltered}>
                  Tìm kiếm
                </Button>
              </Col>
            </Row>
          </Form>
        </Card>
      )}

      <ManageTable
        columns={columns}
        filteredList={displayData}
        loading={loadUsers || loadFiltered}
        currentPage={currentPage}
        pageNumber={displayTotalPages}
        handlePageChange={handlePageChange}
      />

      {/* Detail Modal */}
      <Modal
        title="Chi tiết khách hàng"
        open={detailModalVisible}
        onCancel={() => setDetailModalVisible(false)}
        footer={null}
        width={800}
      >
        {selectedCustomerDetail && (
          <Descriptions bordered column={2}>
            <Descriptions.Item label="User ID" span={2}>
              {selectedCustomerDetail.userId}
            </Descriptions.Item>
            <Descriptions.Item label="Username">
              {selectedCustomerDetail.username}
            </Descriptions.Item>
            <Descriptions.Item label="Họ tên">
              {selectedCustomerDetail.fullName}
            </Descriptions.Item>
            <Descriptions.Item label="Email">
              {selectedCustomerDetail.email}
            </Descriptions.Item>
            <Descriptions.Item label="Số điện thoại">
              {selectedCustomerDetail.phone}
            </Descriptions.Item>
            {"identityCard" in selectedCustomerDetail && (
              <Descriptions.Item label="CMND/CCCD">
                {selectedCustomerDetail.identityCard}
              </Descriptions.Item>
            )}
            <Descriptions.Item label="Địa chỉ" span={2}>
              {selectedCustomerDetail.address}
            </Descriptions.Item>
            <Descriptions.Item label="Ngày sinh">
              {selectedCustomerDetail.dateOfBirth
                ? formatDate(selectedCustomerDetail.dateOfBirth)
                : "N/A"}
            </Descriptions.Item>
            <Descriptions.Item label="Trạng thái">
              <Tag
                color={
                  selectedCustomerDetail.status === "ACTIVE" ? "green" : "red"
                }
              >
                {selectedCustomerDetail.status}
              </Tag>
            </Descriptions.Item>
            <Descriptions.Item label="Roles" span={2}>
              {selectedCustomerDetail.roles &&
              selectedCustomerDetail.roles.length > 0 ? (
                selectedCustomerDetail.roles.map((role) => (
                  <Tag
                    key={role}
                    color={
                      role === "ADMIN"
                        ? "red"
                        : role === "EMPLOYEE"
                        ? "blue"
                        : "green"
                    }
                    style={{ marginBottom: 4 }}
                  >
                    {role}
                  </Tag>
                ))
              ) : (
                <Tag color="default">No roles</Tag>
              )}
            </Descriptions.Item>
            {"loyaltyTier" in selectedCustomerDetail && (
              <Descriptions.Item label="Cấp độ thành viên">
                {selectedCustomerDetail.loyaltyTier || "N/A"}
              </Descriptions.Item>
            )}
            {"bookingCount" in selectedCustomerDetail && (
              <Descriptions.Item label="Số lần đặt vé">
                {selectedCustomerDetail.bookingCount}
              </Descriptions.Item>
            )}{" "}
            {"totalSpending" in selectedCustomerDetail && (
              <Descriptions.Item label="Tổng chi tiêu">
                {formatCurrency(selectedCustomerDetail.totalSpending)}
              </Descriptions.Item>
            )}{" "}
            {"lastOrderDate" in selectedCustomerDetail && (
              <Descriptions.Item label="Lần đặt vé cuối">
                {selectedCustomerDetail.lastOrderDate
                  ? formatDate(selectedCustomerDetail.lastOrderDate)
                  : "N/A"}
              </Descriptions.Item>
            )}
          </Descriptions>
        )}
      </Modal>

      <Modal
        title="Gán Role cho User"
        open={assignModalVisible}
        onOk={handleAssignRole}
        onCancel={() => setAssignModalVisible(false)}
        okText="Gán Role"
        cancelText="Hủy"
      >
        <Select
          style={{ width: "100%" }}
          placeholder="Chọn role mới"
          value={selectedRole}
          onChange={setSelectedRole}
        >
          {roles.map((role) => (
            <Select.Option key={role.name} value={role.name}>
              {role.name}
            </Select.Option>
          ))}
        </Select>
      </Modal>
      <Modal
        title="Chọn Role muốn xóa khỏi User"
        open={removeModalVisible}
        onOk={handleRemoveRoleConfirm}
        onCancel={() => setRemoveModalVisible(false)}
        okText="Xóa Role"
        cancelText="Hủy"
      >
        <Select
          style={{ width: "100%" }}
          placeholder="Chọn role muốn xóa"
          value={removeRole}
          onChange={setRemoveRole}
        >
          {filteredUsers
            ?.find((u) => u.userId === removeUserId)
            ?.roles?.map((role) => (
              <Select.Option key={role} value={role}>
                {role}
              </Select.Option>
            ))}
        </Select>
      </Modal>
    </>
  );
};

export default UserManageList;
