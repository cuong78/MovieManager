import React, { useState, useEffect } from "react";
import styles from "./module-css/AuthPage.module.css";
import UserLayout from "../../layouts/UserLayout/UserLayout.tsx";
import { useForgotPassword, useLogin } from "../../hooks/modules/useAuth.ts";
import AuthLayout from "../../layouts/AuthLayout/AuthLayout.tsx";
import { AuthInput } from "../../components/common/Input.tsx";
import { AuthButton } from "../../components/common/Button.tsx";
import { AuthNavigateTitle } from "../../components/common/Text.tsx";
import { Button, Form, Input, Modal } from "antd";
import { FaFacebookSquare } from "react-icons/fa";
import { apiFacebookLogin } from "../../apis/modules/apiAuth.ts";
import { useAuthContext } from "../../context/AuthContext";
import { toast } from "react-toastify";
import { useNavigate } from "react-router-dom";

const LoginPage: React.FC = () => {
  const [showPassword, setShowPassword] = useState(false);
  const { formData, setFormData, errors, isLoading, handleLogin } = useLogin();
  const { handleDecodeToken } = useAuthContext();
  const [forgotPwdVisible, setForgotPwdVisible] = useState(false);
  const [forgotForm] = Form.useForm();
  const { forgotPassword, isLoading: forgotLoading } = useForgotPassword();
  const navigate = useNavigate();

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleForgotPassword = async (values: any) => {
    const ok = await forgotPassword(values.email);
    if (ok) {
      toast.success("Email đã gửi. Vui lòng kiểm tra và nhập token.");
      setForgotPwdVisible(false);
      forgotForm.resetFields();
    } else {
      toast.error("Gửi email thất bại.");
    }
  };

  const handleLoginFacebook = async () => {
    if (!(window as any).FB) {
      toast.error("Facebook SDK not loaded");
      return;
    }
    (window as any).FB.login(
      function () {
        (window as any).FB.getLoginStatus(function (response: any) {
          if (response.status === "connected") {
            const accessToken = response.authResponse.accessToken;
            apiFacebookLogin(accessToken).then((res) => {
              if (res && res.token) {
                localStorage.setItem("token", res.token);
                localStorage.setItem("refreshToken", res.refreshToken);
                handleDecodeToken(res.token, res.refreshToken);
                // Chuyển hướng đến RedirectPage để xử lý navigation
                navigate("/redirect");
                // window.location.href = "/redirect";
              } else {
                toast.error("Đăng nhập Facebook thất bại!");
              }
            });
          } else {
            toast.error("Bạn chưa đăng nhập Facebook hoặc không cấp quyền.");
          }
        });
      },
      { scope: "public_profile,email" }
    );
  };

  useEffect(() => {
    const parseHashParams = () => {
      const hash = window.location.hash; 
      const hashIndex = hash.indexOf("?");
      if (hashIndex === -1) return {};
  
      const paramString = hash.substring(hashIndex + 1); 
      const params = new URLSearchParams(paramString);
  
      return {
        token: params.get("token"),
        refreshToken: params.get("refreshToken"),
        error: params.get("error"),
      };
    };
  
    const { token, refreshToken, error } = parseHashParams();
  
    if (token && refreshToken) {
      localStorage.setItem("token", token);
      localStorage.setItem("refreshToken", refreshToken);
      if (handleDecodeToken) handleDecodeToken(token, refreshToken);
      navigate("/redirect");
    } else if (error) {
      toast.error(`Đăng nhập Google thất bại: ${error.replace(/_/g, " ")}`);
  
      const cleanedHash = window.location.hash.split("?")[0]; 
      window.history.replaceState({}, document.title, cleanedHash);
    }
  }, [navigate, handleDecodeToken]);
  

  return (
    <div className={styles.loginBackground}>
      <UserLayout
        children={
          <AuthLayout
            mainImage={
              "https://m.media-amazon.com/images/M/MV5BMTM0ZGIzZmQtYTgyZC00MmJiLTkxZjItOWQyYzViMmI3ZDQzXkEyXkFqcGc@._V1_.jpg"
            }
            children={
              <>
                <h2 className={styles.title}>Welcome Back</h2>
                <form
                  onSubmit={(e) => {
                    e.preventDefault();
                    handleLogin().then();
                  }}
                  className={styles.form}
                >
                  <div>
                    <AuthInput
                      name={"username"}
                      label={"Username"}
                      type={"text"}
                      value={formData.username}
                      handleChange={handleChange}
                      error={errors.username}
                    />
                  </div>
                  <div className={styles.formGroup}>
                    <AuthInput
                      name={"password"}
                      label={"Password"}
                      type={showPassword ? "text" : "password"}
                      value={formData.password}
                      handleChange={handleChange}
                      error={errors.password}
                      showPassword={showPassword}
                      setShowPassword={setShowPassword}
                    />
                  </div>
                  <AuthButton isLoading={isLoading} text={"Login"} />

                  <p
                    style={{
                      display: "flex",
                      justifyContent: "end",
                      color: "#6e6e6e",
                      cursor: "pointer",
                    }}
                    onClick={() => setForgotPwdVisible(true)}
                  >
                    Forgot Password?
                  </p>

                  <Modal
                    title="Quên mật khẩu"
                    open={forgotPwdVisible}
                    onCancel={() => setForgotPwdVisible(false)}
                    onOk={() => forgotForm.submit()}
                    loading={forgotLoading}
                    okText="Gửi email"
                  >
                    <Form
                      form={forgotForm}
                      layout="vertical"
                      onFinish={(values) => {
                        handleForgotPassword(values).then();
                      }}
                    >
                      <Form.Item
                        name="email"
                        label="Email của bạn"
                        rules={[
                          { required: true, message: "Vui lòng nhập email" },
                          { type: "email", message: "Email không hợp lệ" },
                        ]}
                      >
                        <Input placeholder="Nhập email để nhận link reset" />
                      </Form.Item>
                    </Form>
                  </Modal>
                </form>
                <p className={styles.orP}>Or</p>
                <div style={{ marginTop: 12, textAlign: "center" }}>
                  <button
                    style={{
                      width: "100%",
                      marginTop: 12,
                      background: "#fff",
                      color: "#222",
                      border: "1px solid #e6e6e6",
                      display: "flex",
                      alignItems: "center",
                      justifyContent: "center",
                      fontSize: 16,
                      height: 44,
                      boxShadow: "none",
                    }}
                    onClick={() => {
                      window.location.href =
                        "http://76.13.212.30:8080/oauth2/authorization/google";
                    }}
                  >
                    <img
                      src={
                        "https://upload.wikimedia.org/wikipedia/commons/thumb/c/c1/Google_%22G%22_logo.svg/768px-Google_%22G%22_logo.svg.png"
                      }
                      style={{ width: 22, marginRight: 8 }}
                      alt={"google"}
                    />
                    Login with Google
                  </button>
                </div>

                <Button
                  icon={
                    <FaFacebookSquare
                      style={{ fontSize: 22, color: "#1877f3", marginRight: 8 }}
                    />
                  }
                  style={{
                    width: "100%",
                    marginTop: 12,
                    background: "#fff",
                    color: "#222",
                    border: "1px solid #e6e6e6",
                    display: "flex",
                    alignItems: "center",
                    justifyContent: "center",
                    fontSize: 16,
                    height: 44,
                    boxShadow: "none",
                  }}
                  size="large"
                  onClick={() => {
                    window.location.href =
                      "http://76.13.212.30:8080/oauth2/authorization/facebook";
                  }}
                >
                  Login with Facebook
                </Button>

                <AuthNavigateTitle
                  text={"Don't have account?"}
                  navigateUrl={"/register"}
                  clickText={"Sign up"}
                />
              </>
            }
          />
        }
      />
    </div>
  );
};

export default LoginPage;
