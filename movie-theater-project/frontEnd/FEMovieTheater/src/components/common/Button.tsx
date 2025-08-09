import React from 'react';
import {FloatButton, Button, Space} from "antd";
import { FaPhoneAlt } from "react-icons/fa";
import { CustomerServiceOutlined } from '@ant-design/icons';
import { SiZalo } from "react-icons/si";
import { FaFacebookMessenger } from "react-icons/fa";
import styles from "./module-css/Button.module.css"
import {useNavigate} from "react-router-dom";
import {IoDocumentTextOutline} from "react-icons/io5";
import {CiEdit} from "react-icons/ci";

export const FloatingButton: React.FC = () => (
    <>
        <FloatButton.Group
            trigger="hover"
            type="primary"
            style={{ insetBlockEnd: 108 }}
            icon={<CustomerServiceOutlined style={{ fontSize: 24 }} />}
            className={styles.floatBtn}
        >
            <FloatButton
                className={styles.floatBtn}
                icon={<FaPhoneAlt style={{ fontSize: 24 }}/>}
            />
            <FloatButton
                className={styles.zaloBtn}
                icon={<SiZalo className={styles.zaloIcon}/>}
            />
            <FloatButton
                className={ styles.messengerBtn}
                icon={<FaFacebookMessenger className={styles.messengerIcon}/>}
            />
        </FloatButton.Group>
    </>
);

interface BasicButtonProps {
    text: string;
    navigateLink: string;
}

export const BasicButton: React.FC<BasicButtonProps> = ({text, navigateLink}) => {
    const navigate = useNavigate();
    return (
        <>
            <Button color="orange" variant="outlined" style={{marginBottom: "80px"}} onClick={() => navigate(`${navigateLink}`)}>
                {text}
            </Button>
        </>
    );
}

interface AuthButtonProps {
    isLoading: boolean;
    text: string;
}

export const AuthButton: React.FC<AuthButtonProps> = ({isLoading, text}) => (
    <button type="submit" className={styles.submitButton} disabled={isLoading}>
        {isLoading ? 'Loading...' : `${text}`}
    </button>
);

interface ManageButtonProps {
    handleShowDetail: any;
    id: string;
    type?: string;
    needStatus?: boolean;
    status?: boolean;
    onChangeStatus?: any
    setUpdateId?: any;
    handleUpdate?: any;
}

export const ManageButton: React.FC<ManageButtonProps> = ({handleShowDetail, type, setUpdateId, id, needStatus, status, onChangeStatus, handleUpdate}) => {
    const navigate = useNavigate();
    return (
        <Space size="middle">
            <Button
                type="text"
                icon={<IoDocumentTextOutline style={{ color: '#53ff4d' }} />}
                className="detail-button"
                onClick={() => handleShowDetail(id)}
            >Detail</Button>
            <Button
                type="text"
                icon={<CiEdit style={{ color: '#ffcd4d' }} />}
                className="edit-button"
                onClick={() => {
                    if (handleUpdate) {
                        setUpdateId?.(id);
                        handleUpdate(true);
                    } else {
                        navigate(`/admin/manage/${type}/edit/${id}`);
                    }
                }}
            >
                Edit
            </Button>
            {needStatus ? (
                <Button
                    type="text"
                    icon={<IoDocumentTextOutline style={status ? { color: '#f15649' } : { color: '#53ff4d' }} />}
                    className="detail-button"
                    onClick={onChangeStatus}
                >{status ? "Unactive" : "Active"}</Button>
            ) : null}
        </Space>
    );
};