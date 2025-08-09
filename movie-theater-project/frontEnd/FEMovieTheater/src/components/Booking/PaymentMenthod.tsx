import React, { useState } from "react";
import styles from "./module-css/BookingConfirmation.module.css";
import { ChevronDown, ChevronUp, Tag } from "lucide-react";
import { Radio, Typography } from "antd";

const { Text } = Typography;

interface PaymentOption {
    payment: string;
    title: string;
    description?: string;
}

interface PaymentMethodProps {
    payments: PaymentOption[];
    selectedPayment: string | null | undefined;
    setSelectedPayment: ((payment: string | null) => void) | undefined;
}

const PaymentMethod: React.FC<PaymentMethodProps> = ({
                                                         payments,
                                                         selectedPayment,
                                                         setSelectedPayment,
                                                     }) => {
    const [expanded, setExpanded] = useState(true);

    const toggleSection = () => {
        setExpanded((prev) => !prev);
    };

    return (
        <div className={styles.card}>
            <div
                className={styles.cardHeader}
                onClick={toggleSection}
                style={{ cursor: "pointer" }}
            >
                <Tag size={18} />
                <h3>Phương thức thanh toán</h3>
                {expanded ? <ChevronUp size={16} /> : <ChevronDown size={16} />}
            </div>

            {expanded && (
                <div className={styles.promotionsContent}>
                    {setSelectedPayment && (
                        <Radio.Group
                            value={selectedPayment}
                            onChange={(e) => setSelectedPayment(e.target.value)}
                            style={{ display: "flex", flexDirection: "column", gap: 12 }}
                        >
                            {payments.map((item) => (
                                <Radio key={item.payment} value={item.payment}>
                                    <Text strong>{item.title}</Text>
                                    {item.description && (
                                        <Text type="secondary" style={{ display: "block", fontSize: 12 }}>
                                            {item.description}
                                        </Text>
                                    )}
                                </Radio>
                            ))}
                        </Radio.Group>
                    )}

                </div>
            )}
        </div>
    );
};

export default PaymentMethod;
