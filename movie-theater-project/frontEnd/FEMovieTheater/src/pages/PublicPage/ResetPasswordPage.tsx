import React, { useState } from "react";
import { Card, Form, Input, Button, Typography } from "antd";
import styles from "./module-css/AuthPage.module.css";
import { apiResetPassword } from "../../apis/modules/apiAuth";
import UserLayout from "../../layouts/UserLayout/UserLayout";
import { useNavigate } from "react-router-dom";

const { Title } = Typography;

const ResetPasswordPage: React.FC = () => {
  const [form] = Form.useForm();
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const urlParams = new URLSearchParams(window.location.search);
  const token = urlParams.get("token");
  const navigate = useNavigate();

  const handleSubmit = async (values: {
    password: string;
    confirmPassword: string;
  }) => {
    const { password, confirmPassword } = values;

    if (password !== confirmPassword) {
      setError("Mật khẩu và xác nhận mật khẩu không khớp.");
      return;
    }
    if (!token) {
      setError("Mã xác nhận không hợp lệ.");
      return;
    }
    setIsLoading(true);
    setError(null);
    const ok = await apiResetPassword(token, password);
    if (ok) navigate("/login");
    if (!ok)
      setError("Đặt lại mật khẩu thất bại. Vui lòng kiểm tra mã hoặc thử lại.");
    setIsLoading(false);
  };

  return (
    <div className={styles.forgotBackground}>
      <UserLayout>
        <div
          style={{
            width: "100%",
            display: "flex",
            justifyContent: "center",
            padding: "80px 0",
          }}
        >
          <Card
            style={{
              width: 400,
              borderRadius: 16,
              boxShadow: "0 4px 20px rgba(0,0,0,0.10)",
            }}
          >
            <Title level={3} style={{ textAlign: "center", marginBottom: 32 }}>
              Đặt lại mật khẩu
            </Title>
            <Form form={form} layout="vertical" onFinish={handleSubmit}>
              <Form.Item
                name="password"
                label="Mật khẩu mới"
                rules={[
                  { required: true, message: "Vui lòng nhập mật khẩu mới" },
                  {
                    min: 6,
                    message: "Mật khẩu tối thiểu 6 ký tự",
                  },
                ]}
              >
                <Input.Password placeholder="Nhập mật khẩu mới" size="large" />
              </Form.Item>
              <Form.Item
                name="confirmPassword"
                label="Xác nhận mật khẩu"
                rules={[
                  { required: true, message: "Vui lòng xác nhận lại mật khẩu" },
                  {
                    min: 6,
                    message: "Mật khẩu tối thiểu 6 ký tự",
                  },
                ]}
              >
                <Input.Password placeholder="Nhập mật khẩu mới" size="large" />
              </Form.Item>
              {error && (
                <div style={{ color: "red", marginBottom: 12 }}>{error}</div>
              )}
              <Form.Item>
                <Button
                  type="primary"
                  htmlType="submit"
                  block
                  size="large"
                  loading={isLoading}
                >
                  Đặt lại mật khẩu
                </Button>
              </Form.Item>
            </Form>
          </Card>
        </div>
      </UserLayout>
    </div>
  );
};

export default ResetPasswordPage;
