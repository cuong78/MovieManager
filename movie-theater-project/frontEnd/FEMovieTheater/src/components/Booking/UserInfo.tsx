import styles from "./module-css/BookingConfirmation.module.css";
import {Mail, User} from "lucide-react";
import React from "react";

interface UserInfoProps {
    isEmployee: boolean | undefined;
    phoneInput: string;
    setPhoneInput: (value: string) => void;
    handlePhoneCheck: () => void;
}

export const UserInfo: React.FC<UserInfoProps> = ({
                                                      isEmployee,
                                                      phoneInput,
                                                      setPhoneInput,
                                                      handlePhoneCheck,
                                                  }) => {

    return (
        <>
            {isEmployee && (
                <div className={styles.card}>
                    <div className={styles.cardHeader}>
                        <User size={18}/>
                        <h3>Kiểm Tra Khách Hàng</h3>
                    </div>
                    <div className={styles.phoneCheck}>
                        <input
                            type="tel"
                            placeholder="Nhập số điện thoại"
                            value={phoneInput}
                            onChange={(e) => setPhoneInput(e.target.value)}
                            className={styles.phoneInput}
                        />
                        <button
                            onClick={handlePhoneCheck}
                            className={styles.checkButton}
                        >
                            Kiểm tra
                        </button>
                    </div>
                </div>
            )}
        </>
    )
}

interface CurrentCustomerProps {
    fullName: string | null;
    email: string | null;
}

export const CurrentCustomer: React.FC<CurrentCustomerProps> = ({fullName, email}) => {
    return (
        <>
            {fullName && email && (
                <div className={styles.card}>
                    <div className={styles.cardHeader}>
                        <User size={18} />
                        <h3>Thông Tin Khách Hàng</h3>
                    </div>
                    <div className={styles.customerInfo}>
                        <div className={styles.customerDetail}>
                            <User size={14} />
                            <span>{fullName}</span>
                        </div>

                        {/*<div className={styles.customerDetail}>*/}
                        {/*  <Phone size={14} />*/}
                        {/*  <span>{phone}</span>*/}
                        {/*</div>*/}
                        <div className={styles.customerDetail}>
                            <Mail size={14} />
                            <span>{email}</span>
                        </div>
                    </div>
                </div>
            )}
        </>
    )
}