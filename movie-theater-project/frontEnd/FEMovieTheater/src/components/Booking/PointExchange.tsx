import React, { useState, useEffect } from "react";
import { Slider, InputNumber, Row, Col, Typography } from "antd";
import { PromotionResponse } from "../../interfaces/modules/promotion.ts";
import { FiGift } from "react-icons/fi";
import styles from "./module-css/PaymentSuccess.module.css";

interface PointExchangeProps {
  selectedPoint: number;
  setSelectedPoint: (point: number) => void;
  maxPoint: number;
  totalPrice: number;
  selectedPromotion: PromotionResponse | null;
  setUseAllPoint: (use: boolean) => void;
  rankDiscount: number;
}

const { Text } = Typography;

const PointExchange: React.FC<PointExchangeProps> = ({
  selectedPoint,
  setSelectedPoint,
  maxPoint,
  totalPrice,
  selectedPromotion,
  setUseAllPoint,
  rankDiscount,
}) => {
  // Tính số điểm tối đa có thể đổi để số tiền còn lại >= 10.000
  const usableLimit =
    totalPrice * (1 - rankDiscount / 100) > 10000
      ? Math.floor((totalPrice * (1 - rankDiscount / 100) - 10000) / 1000)
      : 0;

  const maxUsablePoint = Math.min(maxPoint, usableLimit);

  const [localPoint, setLocalPoint] = useState<number>(selectedPoint);

  // Đồng bộ khi parent reset selectedPoint
  useEffect(() => {
    setLocalPoint(selectedPoint);
  }, [selectedPoint]);

  // Reset nếu đổi promotion
  useEffect(() => {
    setLocalPoint(0);
    setSelectedPoint(0);
  }, [selectedPromotion, setSelectedPoint]);

  const handlePointChange = (value: number | null) => {
    // Giá trị mới, tối thiểu 0, tối đa maxUsablePoint
    let point = Math.max(0, Math.min(value || 0, maxUsablePoint));

    setLocalPoint(point);
    setSelectedPoint(point);
    setUseAllPoint(point === maxUsablePoint);
  };

  const disabled = maxUsablePoint === 0;

  return (
    <div className={styles.card}>
      <div className={styles.cardHeader}>
        <FiGift size={20} />
        <h3>Đổi điểm</h3>
      </div>
      <div className={styles.movieInfo}>
        <Row gutter={16} align="middle">
          <Col span={16}>
            <Slider
              min={0}
              max={maxUsablePoint}
              step={1}
              value={localPoint}
              onChange={handlePointChange}
              disabled={disabled}
              tooltip={{
                formatter: (val) => `${val} điểm (${(val || 0) * 1000}₫)`,
              }}
            />
          </Col>
          <Col span={8}>
            <InputNumber
              min={0}
              max={maxUsablePoint}
              value={localPoint}
              step={1}
              onChange={handlePointChange}
              disabled={disabled}
              formatter={(val) => `${val} điểm`}
              parser={(val) => Number(val?.replace(/[^\d]/g, ""))}
              style={{ width: "100%" }}
            />
          </Col>
        </Row>
        <Text type="secondary">
          1 điểm = 1.000₫ &nbsp;|&nbsp; Điểm hiện có:{" "}
          <strong>{maxPoint}</strong>
          {disabled && (
            <span style={{ color: "crimson", marginLeft: 12 }}>
              (Không thể đổi thêm vì còn tối thiểu 10.000₫)
            </span>
          )}
        </Text>
      </div>
    </div>
  );
};

export default PointExchange;
