import React, { useState } from "react";
import { Row, Col, Modal, Pagination } from "antd";
import { PromotionResponse } from "../../interfaces/modules/promotion.ts";
import styles from "./PromotionList.module.css";

interface PromotionListProps {
  promotions: PromotionResponse[];
  total: number;
}

const PAGE_SIZE = 8;

const formatDate = (dateStr: string): string => {
  const date = new Date(dateStr);
  const day = String(date.getDate()).padStart(2, "0");
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const year = date.getFullYear();
  return `${day}/${month}/${year}`;
};

const PromotionList: React.FC<PromotionListProps> = ({ promotions, total }) => {
  const [currentPage, setCurrentPage] = useState(1);
  const [selectedPromo, setSelectedPromo] = useState<PromotionResponse | null>(
    null
  );

  const startIndex = (currentPage - 1) * PAGE_SIZE;
  const currentPromotions = promotions.slice(
    startIndex,
    startIndex + PAGE_SIZE
  );

  const handleCardClick = (promo: PromotionResponse) => {
    setSelectedPromo(promo);
  };

  const handleModalClose = () => {
    setSelectedPromo(null);
  };

  return (
    <div style={{ padding: "50px" }}>
      <Row gutter={[16, 16]} className={styles.grid}>
        {currentPromotions.map((promo) => (
          <Col key={promo.promotionId} span={6}>
            <div className={styles.card} onClick={() => handleCardClick(promo)}>
              <img
                src={promo.imageUrl}
                alt={promo.title}
                className={styles.cardImage}
              />
              <div className={styles.cardInfo}>
                <h3 className={styles.title}>{promo.title}</h3>
                <p className={styles.discount}>Giảm {promo.discountValue}</p>
              </div>
              <div className={styles.dates}>
                <span>
                  {formatDate(promo.startDate)} - {formatDate(promo.endDate)}
                </span>
              </div>
            </div>
          </Col>
        ))}
      </Row>

      <div
        style={{
          justifyContent: "center",
          display: "flex",
          width: "100%",
          padding: "30px",
        }}
      >
        <Pagination
          current={currentPage}
          pageSize={PAGE_SIZE}
          total={total}
          onChange={(page) => setCurrentPage(page)}
          style={{ textAlign: "center", marginTop: "20px" }}
        />
      </div>

      <Modal
        visible={!!selectedPromo}
        title={selectedPromo?.title}
        onCancel={handleModalClose}
        footer={null}
      >
        {selectedPromo && (
          <div className={styles.modalContent}>
            <img
              src={selectedPromo.imageUrl}
              alt={selectedPromo.title}
              className={styles.modalImage}
            />
            <p>
              <strong>Giá giảm:</strong> {selectedPromo.discountValue}
            </p>
            <p>
              <strong>Giá tối thiểu:</strong> {selectedPromo.minimumOrderValue}
            </p>
            <p>
              <strong>Mô tả:</strong> {selectedPromo.description}
            </p>
            <p>
              <strong>Thời gian:</strong> {formatDate(selectedPromo.startDate)}{" "}
              - {formatDate(selectedPromo.endDate)}
            </p>
            <p>
              <strong>Trạng thái:</strong>{" "}
              {selectedPromo.status ? "Đang diễn ra" : "Đã kết thúc"}
            </p>
          </div>
        )}
      </Modal>
    </div>
  );
};

export default PromotionList;
