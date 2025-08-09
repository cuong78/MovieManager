import React, { useEffect, useState } from "react";
import { useAuthContext } from "../../context/AuthContext.tsx";
import { useUserDetail } from "../../hooks/modules/useUser.ts";
import { UserUpdateInfoRequest } from "../../interfaces/modules/user.ts";
import {
  Tabs,
  Form,
  Input,
  Radio,
  Button,
  Progress,
  Avatar,
  Card,
  Row,
  Col,
  Typography,
  Space,
  Divider,
  Modal,
  Table,
} from "antd";
import {
  UserOutlined,
  PhoneOutlined,
  MailOutlined,
  QuestionCircleOutlined,
} from "@ant-design/icons";
import styles from "./module-css/ProfilePage.module.css";
import { apiGetMyTransactionHistory } from "../../apis/modules/apiTransaction.ts";
import { apiResetPassword } from "../../apis/modules/apiAuth.ts";
import { toast } from "react-toastify";
import AutoLayout from "../../layouts/Layout.tsx";
import { ComponentTitle } from "../../components/common/Text.tsx";
import { useLoyaltyInfoByMe } from "../../hooks/modules/useLoyalty.ts";

const { TabPane } = Tabs;
const { Title, Text } = Typography;

const ProfilePage: React.FC = () => {
  const { user } = useAuthContext();
  const { userProfile, isLoading, fetchUserInfo, updateUserProfile } =
    useUserDetail();
  const { loyaltyInfo, fetchLoyaltyInfo } = useLoyaltyInfoByMe();
  const [form] = Form.useForm();
  const [activeTab, setActiveTab] = useState("2");
  const [transactionHistory, setTransactionHistory] = useState<any[]>([]);
  const [transactionLoading, setTransactionLoading] = useState(false);
  const [changePwdVisible, setChangePwdVisible] = useState(false);
  const [changePwdLoading, setChangePwdLoading] = useState(false);
  const [pwdForm] = Form.useForm();

  useEffect(() => {
    fetchUserInfo().then();
    fetchLoyaltyInfo().then();
    fetchTransactionHistory().then();
  }, []);

  useEffect(() => {
    if (userProfile) {
      form.setFieldsValue({
        fullName: userProfile.fullName,
        dateOfBirth: userProfile.dateOfBirth,
        email: userProfile.email,
        phone: userProfile.phone,
        gender: userProfile.status,
        identityCard: userProfile.identity_Card,
      });
    }
  }, [userProfile, form]);

  const handleUpdateUser = async (values: any) => {
    if (user) {
      const updateData: UserUpdateInfoRequest = {
        fullName: values.fullName,
        dateOfBirth: values.dateOfBirth,
        email: values.email,
        phone: values.phone,
        gender: values.gender,
        identityCard: values.identityCard,
        address: userProfile?.address || "",
      };

      await updateUserProfile(updateData);
      fetchUserInfo().then(); // Refresh user data
    }
  };

  // Get user initials for avatar
  const getInitials = (name: string) => {
    return name
      .split(" ")
      .map((n) => n[0])
      .join("")
      .toUpperCase();
  };

  const fetchTransactionHistory = async () => {
    setTransactionLoading(true);
    try {
      const res = await apiGetMyTransactionHistory({}, 0, 100); // tăng limit nếu cần
      const transactions = res?.transactions || [];

      setTransactionHistory(transactions);
    } catch (e) {
      // toast.error('Không thể lấy lịch sử thanh toán');
    } finally {
      setTransactionLoading(false);
    }
  };

  const handleChangePassword = async (values: any) => {
    setChangePwdLoading(true);
    try {
      const ok = await apiResetPassword(values.oldPassword, values.newPassword);
      if (ok) {
        toast.success("Đổi mật khẩu thành công");
        setChangePwdVisible(false);
        pwdForm.resetFields();
      } else {
        throw new Error();
      }
    } catch {
      toast.error("Đổi mật khẩu thất bại");
    } finally {
      setChangePwdLoading(false);
    }
  };

  return (
    <AutoLayout
      child={
        <div
          style={{
            backgroundColor: "white",
            display: "flex",
            width: "100%",
            justifyContent: "center",
            paddingTop: "10px",
            paddingBottom: "30px",
          }}
        >
          <div style={{ width: "70%" }}>
            <ComponentTitle text={"My Profile"} />
            <Row gutter={24}>
              <Col
                span={8}
                style={{ boxShadow: "0 8px 32px rgba(0, 0, 0, 0.1)" }}
              >
                <Card className={styles["user-overview-card"]}>
                  <div
                    className={styles["user-avatar-container"]}
                    style={{ paddingTop: "40px" }}
                  >
                    <Avatar
                      size={100}
                      icon={<UserOutlined />}
                      className={styles["user-avatar"]}
                    >
                      {user?.fullName ? getInitials(user.fullName) : "U"}
                    </Avatar>
                  </div>

                  <Title level={3} className={styles["user-name"]}>
                    {user?.fullName || "User"}
                  </Title>

                  <Text
                    className={styles["membership-status"]}
                    style={{ color: "#faad14", fontWeight: 700, fontSize: 18 }}
                  >
                    {loyaltyInfo?.currentTierName
                      ? loyaltyInfo?.currentTierName
                      : "No Ranked"}
                  </Text>

                  <div className={styles["loyalty-progress"]}>
                    {loyaltyInfo && (
                      <>
                        {/*<Text strong>{loyaltyInfo?.pointsToNextTier} point to next tier</Text>*/}
                        <Progress
                          percent={Math.min(
                            100,
                            (loyaltyInfo?.currentPoints /
                              (loyaltyInfo?.pointsToNextTier +
                                loyaltyInfo?.currentPoints)) *
                              100
                          )}
                          showInfo={false}
                          strokeColor="#1890ff"
                        />
                        <div className={styles["spending-labels"]}>
                          <Text>0</Text>
                          <Text>{loyaltyInfo?.currentPoints}</Text>
                          <Text>
                            {loyaltyInfo?.pointsToNextTier +
                              loyaltyInfo?.currentPoints}
                          </Text>
                        </div>
                      </>
                    )}
                  </div>

                  <Divider />

                  <div className={styles["contact-info"]}>
                    <Space
                      direction="vertical"
                      size="middle"
                      style={{ width: "100%" }}
                    >
                      <div>
                        <PhoneOutlined /> <Text strong>Hotline:</Text>{" "}
                        <Text>1900 6017</Text>
                      </div>
                      <div>
                        <MailOutlined /> <Text strong>Email:</Text>{" "}
                        <Text>support@cinema.vn</Text>
                      </div>
                      <Button
                        type="primary"
                        icon={<QuestionCircleOutlined />}
                        className={styles["support-button"]}
                      >
                        Gửi hỗ trợ cho tôi
                      </Button>
                    </Space>
                  </div>
                  <Button
                    type="dashed"
                    block
                    style={{ marginTop: 16 }}
                    onClick={() => setChangePwdVisible(true)}
                  >
                    Đổi mật khẩu
                  </Button>
                  <Modal
                    title="Đổi mật khẩu"
                    open={changePwdVisible}
                    onCancel={() => setChangePwdVisible(false)}
                    onOk={() => pwdForm.submit()}
                    confirmLoading={changePwdLoading}
                  >
                    <Form
                      form={pwdForm}
                      layout="vertical"
                      onFinish={handleChangePassword}
                    >
                      <Form.Item
                        name="oldPassword"
                        rules={[
                          { required: true, message: "Nhập mật khẩu cũ" },
                        ]}
                      >
                        <Input.Password />
                      </Form.Item>
                      <Form.Item
                        name="newPassword"
                        rules={[
                          { required: true, message: "Nhập mật khẩu mới" },
                        ]}
                      >
                        <Input.Password />
                      </Form.Item>
                      <Form.Item
                        name="confirmPassword"
                        dependencies={["newPassword"]}
                        rules={[
                          { required: true, message: "Xác nhận mật khẩu mới" },
                          ({ getFieldValue }) => ({
                            validator(_, value) {
                              if (
                                !value ||
                                getFieldValue("newPassword") === value
                              ) {
                                return Promise.resolve();
                              }
                              return Promise.reject(
                                new Error("Mật khẩu không khớp")
                              );
                            },
                          }),
                        ]}
                      >
                        <Input.Password />
                      </Form.Item>
                    </Form>
                  </Modal>
                </Card>
              </Col>

              {/* Right Panel - Tabbed Content Area */}
              <Col span={16}>
                <Card className={styles["tabbed-content-card"]}>
                  <Tabs activeKey={activeTab} onChange={setActiveTab}>
                    <TabPane tab="Lịch Sử Giao Dịch" key="1">
                      <div className={styles["tab-content"]}>
                        <Table
                          dataSource={transactionHistory}
                          loading={transactionLoading}
                          rowKey="bookingId"
                          columns={[
                            {
                              title: "Mã GD",
                              dataIndex: "bookingId",
                              key: "bookingId",
                              render: (id: string) =>
                                id.length > 8 ? `${id.slice(0, 8)}…` : id,
                            },
                            {
                              title: "Ngày",
                              dataIndex: "paymentDate",
                              key: "paymentDate",
                              render: (iso: string) => {
                                const d = new Date(iso);
                                return (
                                  d.toLocaleDateString("vi-VN", {
                                    day: "2-digit",
                                    month: "2-digit",
                                    year: "numeric",
                                  }) +
                                  " " +
                                  d.toLocaleTimeString("vi-VN", {
                                    hour: "2-digit",
                                    minute: "2-digit",
                                  })
                                );
                              },
                            },
                            {
                              title: "Số tiền",
                              dataIndex: "amountPaid",
                              key: "amountPaid",
                              render: (v: number) => v?.toLocaleString() + "đ",
                            },
                            {
                              title: "Trạng thái",
                              dataIndex: "status",
                              key: "status",
                            },
                            {
                              title: "Phương thức",
                              dataIndex: "paymentMethod",
                              key: "paymentMethod",
                            },
                          ]}
                          pagination={false}
                        />
                      </div>
                    </TabPane>

                    <TabPane tab="Thông Tin Cá Nhân" key="2">
                      <div className={styles["tab-content"]}>
                        <Form
                          form={form}
                          layout="vertical"
                          onFinish={handleUpdateUser}
                          disabled={isLoading}
                        >
                          <Form.Item
                            name="fullName"
                            label="Full Name"
                            rules={[
                              {
                                required: true,
                                message: "Please enter your full name",
                              },
                            ]}
                          >
                            <Input placeholder="Enter your full name" />
                          </Form.Item>

                          <Form.Item
                            name="dateOfBirth"
                            label="Date of Birth"
                            rules={[
                              {
                                required: true,
                                message: "Please enter your date of birth",
                              },
                            ]}
                          >
                            <Input placeholder="DD/MM/YYYY" />
                          </Form.Item>

                          <Form.Item
                            name="email"
                            label="Email"
                            rules={[
                              {
                                required: true,
                                message: "Please enter your email",
                              },
                              {
                                type: "email",
                                message: "Please enter a valid email",
                              },
                            ]}
                          >
                            <Input placeholder="Enter your email" />
                          </Form.Item>

                          <Form.Item
                            name="phone"
                            label="Phone Number"
                            rules={[
                              {
                                required: true,
                                message: "Please enter your phone number",
                              },
                            ]}
                          >
                            <Input placeholder="Enter your phone number" />
                          </Form.Item>

                          <Form.Item
                            name="gender"
                            label="Gender"
                            rules={[
                              {
                                required: true,
                                message: "Please select your gender",
                              },
                            ]}
                          >
                            <Radio.Group>
                              <Radio value="MALE">Male</Radio>
                              <Radio value="FEMALE">Female</Radio>
                              <Radio value="OTHER">Other</Radio>
                            </Radio.Group>
                          </Form.Item>

                          <Form.Item name="identityCard" label="Identity Card	">
                            <Input placeholder="Enter your identity card number" />
                          </Form.Item>

                          <Form.Item>
                            <Button
                              type="primary"
                              htmlType="submit"
                              loading={isLoading}
                            >
                              Cập nhật
                            </Button>
                          </Form.Item>
                        </Form>
                      </div>
                    </TabPane>

                    <TabPane tab="Thông Báo" key="3">
                      <div className={styles["tab-content"]}>
                        <p>Notifications will be displayed here.</p>
                      </div>
                    </TabPane>

                    <TabPane tab="Quà Tặng" key="4">
                      <div className={styles["tab-content"]}>
                        <p>Gifts will be displayed here.</p>
                      </div>
                    </TabPane>

                    <TabPane tab="Chính Sách" key="5">
                      <div className={styles["tab-content"]}>
                        <p>Policies will be displayed here.</p>
                      </div>
                    </TabPane>
                  </Tabs>
                </Card>
              </Col>
            </Row>
          </div>
        </div>
      }
    />
  );
};

export default ProfilePage;
