import styles from "../module-css/PaymentSuccess.module.css"
import { ChevronUp, ChevronDown } from 'lucide-react';
import React from "react";

interface SectionCardProps {
    title: React.ReactNode;
    count?: number;
    expanded: boolean;
    onUnexpanded: (uex: boolean) => void;
    children: React.ReactNode;
}

export const SectionCard: React.FC<SectionCardProps> = ({ title, count, expanded, onUnexpanded, children }) => {
    return (
        <div className={styles.card}>
            <div
                className={styles.cardHeader}
                onClick={() => onUnexpanded(!expanded)}
                style={{ cursor: 'pointer' }}
            >
                {typeof title === 'string' ? <h3>{title} {count && (<>({count})</>)}</h3> : <>{title} {count &&
                    <span>({count})</span>}</>}
                {expanded ? <ChevronUp size={16} /> : <ChevronDown size={16} />}
            </div>

            {expanded && (
                <div className={styles.cardContent}>
                    {children}
                </div>
            )}
        </div>
    );
};
