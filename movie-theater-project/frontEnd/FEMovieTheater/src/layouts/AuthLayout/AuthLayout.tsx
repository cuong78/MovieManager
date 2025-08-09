import React from "react";
import styles from "./AuthLayout.module.css"

interface AuthLayoutProps {
    children: React.ReactNode;
    mainImage?: string;
}

const AuthLayout: React.FC<AuthLayoutProps> = ({children, mainImage}) => {
    return (
        <>
            <div className={styles.authContainer}>
                <div className={styles.card}>
                    <div className={styles.imageSection}>
                        <img
                            src={mainImage}
                            alt="movie"
                            className={styles.mainImage}
                        />
                    </div>
                    <div className={styles.formSection}>
                        <div className={styles.logoFrame}>
                            <img
                                src={"https://res.cloudinary.com/dchh42alp/image/upload/v1748568319/hr7f3jarx9doa3yqakuc.png"}
                                alt={"logo"}
                                className={styles.logoImage}
                            />
                        </div>
                        <div className={styles.authForm}>
                            {children}
                        </div>
                    </div>
                </div>
            </div>
        </>
    );
};

export default AuthLayout;