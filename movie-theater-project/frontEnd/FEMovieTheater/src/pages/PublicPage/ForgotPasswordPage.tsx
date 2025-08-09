import React, { useState, useEffect } from "react";
import { Card, Form, Input, Button, Typography, Result } from "antd";
import styles from "./module-css/AuthPage.module.css";
import { useForgotPassword } from "../../hooks/modules/useAuth.ts";
import UserLayout from "../../layouts/UserLayout/UserLayout";
import AuthLayout from "../../layouts/AuthLayout/AuthLayout";

const { Title } = Typography;

const ForgotPasswordPage: React.FC = () => {
  const [form] = Form.useForm();
  const { forgotPassword, isLoading } = useForgotPassword();
  const [isSuccess, setIsSuccess] = useState<boolean>(false);
  const [fbReady, setFbReady] = useState(false);

  useEffect(() => {
    (window as any).fbAsyncInit = function () {
      setFbReady(true);
    };
    if ((window as any).FB) setFbReady(true);
  }, []);

  const handleSubmit = async (values: { email: string }) => {
    setIsSuccess(await forgotPassword(values.email));
  };

  const handleFacebookLogin = () => {
    if ((window as any).FB) {
      (window as any).FB.login(function(response: any) {
        // ... như cũ
      }, {scope: 'email'});
    } else {
      alert('Facebook SDK not loaded');
    }
  };

  return (
    <div className={styles.forgotBackground}>
      <UserLayout>
        <AuthLayout>
          <div style={{ width: "100%", display: "flex", justifyContent: "center", padding: "80px 0" }}>
            <Card style={{ width: 400, borderRadius: 16, boxShadow: "0 4px 20px rgba(0,0,0,0.10)" }}>
              <Title level={3} style={{ textAlign: "center", marginBottom: 32 }}>Quên mật khẩu</Title>
              {!isSuccess ? (
                <Form form={form} layout="vertical" onFinish={handleSubmit}>
                  <Form.Item
                    name="email"
                    label="Email"
                    rules={[
                      { required: true, message: "Vui lòng nhập email" },
                      { type: "email", message: "Email không hợp lệ" },
                    ]}
                  >
                    <Input placeholder="Nhập email của bạn" size="large" />
                  </Form.Item>
                  <Form.Item>
                    <Button type="primary" htmlType="submit" block size="large" loading={isLoading}>
                      Gửi mã đặt lại mật khẩu
                    </Button>
                  </Form.Item>
                </Form>
              ) : (
                <Result
                  status="success"
                  title="Đã gửi mã đặt lại mật khẩu!"
                  subTitle="Vui lòng kiểm tra email của bạn để lấy mã đặt lại mật khẩu."
                />
              )}
            </Card>
          </div>
        </AuthLayout>
      </UserLayout>
    </div>
  );
};

export default ForgotPasswordPage;