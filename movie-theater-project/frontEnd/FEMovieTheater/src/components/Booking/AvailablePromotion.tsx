import React, { useState, useMemo, useRef } from "react";
import { AutoComplete, Input, Typography } from "antd";
import { ChevronDown, ChevronUp, Tag } from "lucide-react";
import { PromotionResponse } from "../../interfaces/modules/promotion.ts";
import styles from "./module-css/BookingConfirmation.module.css";
import { useCouponCheck } from "../../hooks/modules/useCoupon.ts";
import { CouponResponse } from "../../interfaces/modules/coupon.ts";

const { Text } = Typography;

interface AvailablePromotionProps {
  promotions: PromotionResponse[];
  setSelectedPromotion?: (promo: PromotionResponse | null) => void;
  setSelectedCoupon?: (coupon: CouponResponse | null) => void;
}

const formatCurrency = (value: number): string =>
  new Intl.NumberFormat("vi-VN").format(value);

const AvailablePromotion: React.FC<AvailablePromotionProps> = ({
  promotions,
  setSelectedPromotion,
  setSelectedCoupon,
}) => {
  const [inputValue, setInputValue] = useState("");
  // const [couponCode, setCouponCode] = useState("");
  const { checkCoupon } = useCouponCheck();
  const [coupon, setCoupon] = useState<CouponResponse | null>(null);
  const [promotion, setPromotion] = useState<PromotionResponse | null>(null);

  // map title.lowercase -> PromotionResponse
  const titleMap = useMemo(
    () => new Map(promotions.map((p) => [p.title.toLowerCase(), p])),
    [promotions]
  );

  // chuẩn bị options cho AutoComplete
  const options = useMemo(
    () =>
      promotions.map((promo) => ({
        value: promo.title,
        label: (
          <div className={styles.opt}>
            <Text strong>{promo.title}</Text>
            {promo.description && (
              <div>
                <Text type="secondary" style={{ fontSize: 12 }}>
                  {promo.description} – {formatCurrency(promo.discountValue)}%
                </Text>
              </div>
            )}
          </div>
        ),
      })),
    [promotions]
  );

  // debounce timer
  const debounceRef = useRef<number | null>(null);

  const handleSelect = (value: string) => {
    setInputValue(value);
    const promo = titleMap.get(value.trim().toLowerCase());
    if (promo) {
      setCoupon(null);
      setPromotion(promo);
      setSelectedPromotion?.(promo);
    }
  };

  const handleSearch = (value: string) => {
    setInputValue(value);

    // nếu nhập đúng tên Promotion thì apply ngay
    const key = value.trim().toLowerCase();
    const promo = titleMap.get(key);
    if (promo) {
      setCoupon(null);
      setPromotion(promo);
      setSelectedPromotion?.(promo);
      return;
    }

    // khác thì reset promotion, bắt đầu debounce kiểm tra coupon
    setPromotion(null);
    setSelectedPromotion?.(null);

    if (debounceRef.current) window.clearTimeout(debounceRef.current);

    debounceRef.current = window.setTimeout(() => {
      const code = value.trim().toUpperCase();
      if (code) {
        checkCoupon(code).then((res) => {
          if (res) {
            setCoupon(res);
            setSelectedCoupon?.(res);
          } else {
            setCoupon(null);
            setSelectedCoupon?.(null);
          }
        });
      }
    }, 500);
  };

  // sections
  const [expandedSections, setExpandedSections] = useState({
    promotions: true,
    coupons: true,
    // ...nếu có thêm sections khác
  });
  const toggleSection = (sec: keyof typeof expandedSections) =>
    setExpandedSections((prev) => ({
      ...prev,
      [sec]: !prev[sec],
    }));

  return (
    <div className={styles.card}>
      <div
        className={styles.cardHeader}
        onClick={() => toggleSection("promotions")}
        style={{ cursor: "pointer" }}
      >
        <Tag size={18} />
        <h3>Mã Khuyến Mãi / Coupon</h3>
        {expandedSections.promotions ? (
          <ChevronUp size={16} />
        ) : (
          <ChevronDown size={16} />
        )}
      </div>

      {expandedSections.promotions && (
        <div className={styles.promotionsContent}>
          <AutoComplete
            style={{ width: "100%" }}
            options={options}
            value={inputValue}
            onSelect={handleSelect}
            onSearch={handleSearch}
            placeholder="Chọn khuyến mãi hoặc nhập mã coupon"
          >
            <Input.Search
              allowClear
              onChange={(e) => {
                // setCouponCode(e.target.value);
                setInputValue(e.target.value);
              }}
            />
          </AutoComplete>

          {/* Promotion info */}
          {promotion && (
            <div className={styles.promoInfo}>
              <Text strong>Promotion:</Text> {promotion.title} –{" "}
              <Text type="success">
                {formatCurrency(promotion.discountValue)}%
              </Text>
            </div>
          )}

          {/* Coupon info */}
          {coupon && (
            <div className={styles.couponInfo}>
              <Text strong>Coupon:</Text> {coupon.code} –{" "}
              <Text type="success">
                {formatCurrency(coupon.discountValue)}%
              </Text>
            </div>
          )}

          {/* Not found */}
          {!promotion && !coupon && inputValue && (
            <Text type="danger">Không tìm thấy mã khuyến mãi hoặc coupon.</Text>
          )}
        </div>
      )}
    </div>
  );
};

export default AvailablePromotion;
