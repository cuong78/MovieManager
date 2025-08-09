import React from "react";
import { Card, Row, Col, Button } from "antd";
import styles from "./module-css/MemberPaymentPage.module.css";
import { apiCreateVNPayUrl } from "../../apis/modules/apiPayment.ts";
import AutoLayout from "../../layouts/Layout.tsx";

const MemberPaymentPage: React.FC = () => {
  const handleSelect = async (method: string) => {
    if (method === "VNPAY") {
      const result = await apiCreateVNPayUrl();
      if (result) window.open(result, "_blank");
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
                  onClick={() => handleSelect("VISA")}
                >
                  <img
                    src="https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTSwylbyPIVh9tCDuQppPNsEYuC9kbZsr7gEA&s"
                    alt="Visa"
                    className={styles.logo}
                  />
                </Button>
              </Col>
              <Col xs={24} sm={12} md={8}>
                <Button
                  className={styles.paymentButton}
                  onClick={() => handleSelect("VNPAY")}
                >
                  <img
                    src="https://vinadesign.vn/uploads/images/2023/05/vnpay-logo-vinadesign-25-12-57-55.jpg"
                    alt="VNPay"
                    className={styles.logo}
                  />
                </Button>
              </Col>
            </Row>
          </Card>
        </div>
      }
    />
  );
};

export default MemberPaymentPage;
