import React, { useMemo } from "react";
import {
  Avatar,
  Breadcrumb,
  Dropdown,
  Layout,
  MenuProps,
  Steps,
  theme,
} from "antd";
import { useAuthContext } from "../../context/AuthContext.tsx";
import { useNavigate } from "react-router-dom";
import styles from "./EmployeeLayout.module.css";
import { FaSignOutAlt } from "react-icons/fa";
import { AiOutlineSchedule } from "react-icons/ai";
import { UserOutlined } from "@ant-design/icons";

const { Header, Content } = Layout;

interface UserLayoutProps {
  children: React.ReactNode;
  showScanHeader?: boolean;
  showOrderButton?: boolean;
  onOrderClick?: () => void;
  onScanClick?: () => void;
  scanActive?: boolean;
}

const EmployeeLayout: React.FC<UserLayoutProps> = ({
  children,
  showScanHeader,
  onOrderClick,
  onScanClick,
  scanActive,
}) => {
  const {
    token: { colorBgContainer, borderRadiusLG },
  } = theme.useToken();

  const { handleLogout } = useAuthContext();
  const navigate = useNavigate();

  const getCurrentStep = useMemo(() => {
    const hashPath = location.hash.replace(/^#/, ""); // loại bỏ dấu #

    if (
      hashPath === "/employee" ||
      hashPath === "/employee/" ||
      hashPath === "/employee/select-movie"
    ) {
      return 0;
    } else if (hashPath.includes("/employee/movie/")) {
      return 1;
    } else if (hashPath.includes("/booking/select-seat/")) {
      return 2;
    } else if (hashPath.includes("/employee/booking/confirm")) {
      return 3;
    } else if (hashPath.includes("/employee/booking-result-detail")) {
      return 4;
    }

    return -1; // Không hiển thị Steps
  }, [location.hash]);

  const getStepStatus = (
    stepIndex: number
  ): "finish" | "process" | "wait" | "error" => {
    if (stepIndex < getCurrentStep) return "finish";
    if (stepIndex === getCurrentStep) return "process";
    return "wait";
  };

  const items: MenuProps["items"] = [
    {
      key: "3",
      label: (
        <a
          className={styles.liItem}
          onClick={() => navigate("/employee/profile")}
        >
          <AiOutlineSchedule className={styles.liIcon} /> Profile
        </a>
      ),
    },
    {
      key: "4",
      label: (
        <a
          className={styles.liItem}
          onClick={() => navigate("/employee/my-schedule")}
        >
          <AiOutlineSchedule className={styles.liIcon} /> My Schedule
        </a>
      ),
    },
    {
      key: "5",
      label: (
        <a
          className={styles.liItem}
          onClick={() => {
            handleLogout();
            navigate("/login");
          }}
        >
          <FaSignOutAlt className={styles.liIcon} /> Logout
        </a>
      ),
    },
  ];

  const stepsConfig = [
    {
      title: "Booking MovieList",
      status: getStepStatus(0),
    },
    {
      title: "Booking Time",
      status: getStepStatus(1),
    },
    {
      title: "Booking Seat",
      status: getStepStatus(2),
    },
    {
      title: "Confirm",
      status: getStepStatus(3),
    },
    {
      title: "Done",
      status: getStepStatus(4),
    },
  ];

  // QR code SVG icon component
  const QrCodeSVG = () => (
    <svg width="28" height="28" viewBox="0 0 24 24" fill="none">
      <rect x="3" y="3" width="7" height="7" stroke="#1890ff" strokeWidth="2" />
      <rect
        x="3"
        y="14"
        width="7"
        height="7"
        stroke="#1890ff"
        strokeWidth="2"
      />
      <rect
        x="14"
        y="3"
        width="7"
        height="7"
        stroke="#1890ff"
        strokeWidth="2"
      />
      <rect
        x="14"
        y="14"
        width="3"
        height="3"
        stroke="#1890ff"
        strokeWidth="2"
      />
      <rect
        x="19"
        y="19"
        width="2"
        height="2"
        stroke="#1890ff"
        strokeWidth="2"
      />
      <rect
        x="14"
        y="19"
        width="2"
        height="2"
        stroke="#1890ff"
        strokeWidth="2"
      />
      <rect
        x="19"
        y="14"
        width="2"
        height="2"
        stroke="#1890ff"
        strokeWidth="2"
      />
    </svg>
  );

  return (
    <Layout>
      <Header
        style={{
          display: "flex",
          alignItems: "center",
          backgroundColor: "#283447",
        }}
      >
        <div
          style={{
            width: "100%",
            display: "flex",
            justifyContent: "space-between",
            alignItems: "center",
          }}
        >
          <div style={{ display: "flex", alignItems: "center", gap: "20px" }}>
            <h3
              style={{
                color: "white",
                fontSize: "20px",
                margin: 0,
                cursor: "pointer",
                userSelect: "none",
              }}
              onClick={() => navigate("/employee")}
            >
              Theater Staff - Movie Booking
            </h3>
            {showScanHeader && (
              <>
                <button
                  style={{
                    display: "flex",
                    alignItems: "center",
                    gap: 8,
                    background: scanActive ? "#00b96b" : "#fff",
                    color: scanActive ? "#fff" : "#00b96b",
                    border: scanActive ? "none" : "2px solid #00b96b",
                    borderRadius: 6,
                    fontWeight: 600,
                    fontSize: 16,
                    padding: "6px 18px 6px 12px",
                    cursor: scanActive ? "default" : "pointer",
                    boxShadow: scanActive
                      ? "0 2px 8px rgba(0,0,0,0.08)"
                      : "0 2px 8px rgba(0,0,0,0.04)",
                    transition: "background 0.2s, color 0.2s",
                  }}
                  title="Scan Ticket"
                  onClick={scanActive ? undefined : onScanClick}
                  disabled={scanActive}
                >
                  <QrCodeSVG />
                  <span style={{ marginLeft: 2 }}>Scan Ticket</span>
                </button>
                <button
                  style={{
                    display: "flex",
                    alignItems: "center",
                    gap: 6,
                    background: !scanActive ? "#00b96b" : "#fff",
                    color: !scanActive ? "#fff" : "#00b96b",
                    border: !scanActive ? "none" : "2px solid #00b96b",
                    borderRadius: 6,
                    fontWeight: 600,
                    fontSize: 16,
                    padding: "6px 18px 6px 12px",
                    cursor: !scanActive ? "default" : "pointer",
                    boxShadow: !scanActive
                      ? "0 2px 8px rgba(0,0,0,0.08)"
                      : "0 2px 8px rgba(0,0,0,0.04)",
                    transition: "background 0.2s, color 0.2s",
                    height: "44px",
                  }}
                  onClick={onOrderClick}
                  disabled={!scanActive}
                >
                  <span style={{ fontWeight: 700 }}>Order</span>
                </button>
              </>
            )}
          </div>
          <div style={{ display: "flex", alignItems: "center", gap: "15px" }}>
            <Dropdown
              menu={{ items }}
              trigger={["hover"]}
              transitionName={""}
              placement={"bottomRight"}
            >
              <button
                className={styles.infoBtn}
                style={{
                  display: "flex",
                  alignItems: "center",
                  gap: "10px",
                  backgroundColor: "#283447",
                }}
              >
                <div
                  style={{
                    border: "2px solid rgb(215, 215, 215)",
                    borderRadius: "100px",
                    display: "inline-block",
                  }}
                >
                  <Avatar icon={<UserOutlined />} />
                </div>
              </button>
            </Dropdown>
          </div>
        </div>
      </Header>
      <Content style={{ padding: "0 48px" }}>
        <Breadcrumb />

        <div
          style={{
            background: colorBgContainer,
            minHeight: 280,
            padding: 24,
            borderRadius: borderRadiusLG,
          }}
        >
          {getCurrentStep >= 0 && (
            <div className="mb-8 flex justify-center">
              <div
                className="w-4/5 max-w-3xl"
                style={{
                  width: "100%",
                  display: "flex",
                  justifyContent: "center",
                }}
              >
                <Steps
                  style={{ width: "90%" }}
                  className={styles.customSteps}
                  current={getCurrentStep}
                  items={stepsConfig}
                  size="small"
                />
              </div>
            </div>
          )}

          {children}
        </div>
      </Content>
    </Layout>
  );
};

export default EmployeeLayout;
