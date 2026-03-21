import React, { useState, useRef, useEffect } from "react";
import { Card, Row, Col, Button, Modal } from "antd";
import styles from "./module-css/MemberPaymentPage.module.css";
import { apiCreateVietQrPayment, apiCheckPaymentStatus } from "../../apis/modules/apiPayment.ts";
import AutoLayout from "../../layouts/Layout.tsx";
import { toast } from "react-toastify";
import { useNavigate } from "react-router-dom";

const MemberPaymentPage: React.FC = () => {
  const [qrModalVisible, setQrModalVisible] = useState(false);
  const [qrData, setQrData] = useState<any>(null);
  const pollingRef = useRef<ReturnType<typeof setInterval> | null>(null);
  const navigate = useNavigate();

  useEffect(() => {
    return () => {
      if (pollingRef.current) clearInterval(pollingRef.current);
    };
  }, []);

  const startPaymentPolling = () => {
    if (pollingRef.current) clearInterval(pollingRef.current);
    pollingRef.current = setInterval(async () => {
      try {
        const status = await apiCheckPaymentStatus();
        if (status?.status === "PAID") {
          if (pollingRef.current) clearInterval(pollingRef.current);
          setQrModalVisible(false);
          toast.success("Thanh toán thành công!");
          navigate("/booking-result-detail");
        } else if (status?.status === "EXPIRED" || status?.status === "NONE") {
          if (pollingRef.current) clearInterval(pollingRef.current);
          setQrModalVisible(false);
          toast.error("Hết thời gian thanh toán!");
        }
      } catch (e) {
        console.error("Polling error:", e);
      }
    }, 3000);
  };

  const handleSelect = async (method: string) => {
    if (method === "VIETQR") {
      try {
        const result = await apiCreateVietQrPayment();
        if (result) {
          setQrData(result);
          setQrModalVisible(true);
          startPaymentPolling();
        }
      } catch (e) {
        toast.error("Không thể tạo mã QR thanh toán!");
      }
    }
  };

  return (
    <AutoLayout
      child={
        <div className={styles.container}>
          <Card title="Chọn phương thức thanh toán" className={styles.card}>
            <Row gutter={16} justify="center">
              <Col xs={24} sm={12} md={8}>
                <Button
                  className={styles.paymentButton}
                  onClick={() => handleSelect("VIETQR")}
                >
                  <div style={{ textAlign: "center" }}>
                    <img
                      src="https://vietqr.net/img/vietQR%20-%20Pair.png"
                      alt="VietQR"
                      className={styles.logo}
                      style={{ maxHeight: 40 }}
                    />
                    <p style={{ marginTop: 8 }}>Chuyển khoản ngân hàng</p>
                  </div>
                </Button>
              </Col>
            </Row>
          </Card>

          {/* VietQR Payment Modal */}
          <Modal
            title="Quét mã QR để thanh toán"
            open={qrModalVisible}
            onCancel={() => { if (pollingRef.current) clearInterval(pollingRef.current); setQrModalVisible(false); }}
            footer={null}
            centered
            width={450}
          >
            <div style={{ textAlign: "center", padding: "20px" }}>
              {qrData?.qrData?.qrDataURL ? (
                <img src={qrData.qrData.qrDataURL} alt="VietQR" style={{ maxWidth: "350px" }} />
              ) : qrData?.qrData?.qrCode ? (
                <img src={`data:image/png;base64,${qrData.qrData.qrCode}`} alt="VietQR" style={{ maxWidth: "350px" }} />
              ) : (
                <p>Đang tạo mã QR...</p>
              )}
              <div style={{ marginTop: 16 }}>
                <p style={{ fontSize: 18, fontWeight: "bold", color: "#1890ff" }}>
                  Số tiền: {qrData?.totalPrice?.toLocaleString("vi-VN")} VNĐ
                </p>
                <p style={{ color: "#888" }}>Mở app ngân hàng và quét mã QR để thanh toán</p>
                <p style={{ color: "#ff4d4f", fontSize: 13 }}>⏳ Thanh toán sẽ tự động được xác nhận</p>
              </div>
            </div>
          </Modal>
        </div>
      }
    />
  );
};

export default MemberPaymentPage;
