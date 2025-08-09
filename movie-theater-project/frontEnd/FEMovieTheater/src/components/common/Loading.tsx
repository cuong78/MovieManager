import React from "react";
import {BarLoader, ClipLoader} from "react-spinners";
import styles from "./module-css/Loading.module.css";

interface LoadingProps {
    type: 'Component' | 'Redirect';
}
export const LoadingComponent: React.FC<LoadingProps> = ({type}) => {

    return (
        <div className={styles.overlay}>
            <div className={styles.content}>
                {type === 'Component' ? (
                    <ClipLoader
                        size={50}
                        color={"#77a6f7"}
                    />
                ) : (
                    <>
                        <BarLoader
                            height={4}
                            speedMultiplier={1}
                            width={200}
                            color={"#77a6f7"}
                        />
                        <div className={styles.textContainer}>
                            Đang chuyển hướng<span className={styles.dots} />
                        </div>
                    </>
                )}

            </div>
        </div>
    );
};