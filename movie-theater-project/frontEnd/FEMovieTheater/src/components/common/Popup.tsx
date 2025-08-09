import React, { useState } from 'react';
import {Button, Modal, Spin} from 'antd';

interface YouTubePopupProps {
    trailerUrl: string;
}

export const YouTubePopup: React.FC<YouTubePopupProps> = ({trailerUrl}) => {
    const [open, setOpen] = useState(false);

    const getEmbedLink = (url: string) => {
        const videoId = url.split("v=")[1]?.split("&")[0];
        return `https://www.youtube.com/embed/${videoId}?autoplay=1`;
    };

    return (
        <>
            <Button type="primary" onClick={() => setOpen(true)}>
                Watch Trailer
            </Button>
            <Modal
                open={open}
                onCancel={() => setOpen(false)}
                footer={null}
                width={800}
                centered
            >
                <div style={{ position: 'relative', paddingBottom: '56.25%', height: 0 }}>
                    <iframe
                        src={getEmbedLink(trailerUrl)}
                        frameBorder="0"
                        allow="autoplay; encrypted-media"
                        allowFullScreen
                        title="YouTube Video"
                        style={{
                            position: 'absolute',
                            top: 0,
                            left: 0,
                            width: '100%',
                            height: '100%',
                            borderRadius: 8
                        }}
                    />
                </div>
            </Modal>
        </>
    );
};

interface DetailPopupProps {
    title?: string;
    isVisible: boolean;
    handleClose: any;
    isLoading: boolean;
    children: React.ReactNode;
    width?: number;
}

export const OpenPopup: React.FC<DetailPopupProps> = ({title, isVisible, handleClose, isLoading, children, width=800}) => {
    return (
        <Modal
            title={title}
            open={isVisible}
            onCancel={handleClose}
            footer={[
                <Button key="close" onClick={handleClose}>
                    Close
                </Button>
            ]}
            width={width}
        >
            {isLoading ? (
                <div style={{ textAlign: 'center', padding: '50px' }}>
                    <Spin size="large" />
                </div>
            ) : (
                <div style={{maxHeight: '70vh', overflowY: 'auto', padding: '20px'}}>
                    {children}
                </div>
            )}
        </Modal>
    );
}

