import React from "react";
import styles from "./module-css/Footer.module.css";
import { FaYoutube, FaFacebookSquare, FaInstagramSquare, FaPhoneAlt, FaBookmark } from "react-icons/fa";
import { AiFillTikTok } from "react-icons/ai";
import { IoMdMail } from "react-icons/io";
import {useNavigate} from "react-router-dom";

const Footer: React.FC = () => {
    const navigate = useNavigate();

    return (
        <div className={styles.footerWrapper}>
            <div className={styles.footerContainer}>
                <div className={styles.footerTop}>
                    <div className={styles.column}>
                        <h3>INTRODUTION</h3>
                        <p onClick={() => navigate("/about-us")}>About Us</p>
                        <p>Terms of Use</p>
                        <p>Operating Regulations</p>
                        <p>Privacy Policy</p>
                    </div>

                    <div className={styles.column}>
                        <h3>MOVIE HIGHLIGHTS</h3>
                        <p>Movie Genres</p>
                        <p>Comments</p>
                        <p>Movie Blogs</p>
                        <p>Best Movies of the Month</p>
                    </div>

                    <div className={styles.column}>
                        <h3>SUPPORT</h3>
                        <p>Feedback</p>
                        <p>Sales & Services</p>
                        <p>Theaters / Ticket Prices</p>
                        <p>Recruitment</p>
                        <p>FAQ</p>
                    </div>

                    <div className={styles.column}>
                        <img
                            src="https://res.cloudinary.com/dchh42alp/image/upload/v1748509972/c6ih3ihcetqqckyipqpn.jpg"
                            alt="logo"
                            className={styles.logo}
                        />
                        <div className={styles.socialIcons}>
                            <FaFacebookSquare />
                            <FaYoutube />
                            <FaInstagramSquare />
                            <AiFillTikTok />
                        </div>
                        <img
                            src="https://www.galaxycine.vn/_next/static/media/glx_trade.61f6c35c.png"
                            alt="policy"
                            className={styles.policyImage}
                        />
                    </div>
                </div>

                <div className={styles.footerBottom}>
                    <img
                        src="https://res.cloudinary.com/dchh42alp/image/upload/v1748509972/c6ih3ihcetqqckyipqpn.jpg"
                        alt="logo"
                        className={styles.footerBottomLogo}
                    />
                    <div className={styles.footerBottomContent}>
                        <h3>Group_5 Film JSC</h3>
                        <p>D1, Long Thạnh Mỹ, Thủ Đức, Thành phố Hồ Chí Minh</p>
                        <div className={styles.contactRow}>
                            <div className={styles.contactItem}>
                                -<FaBookmark />:<p>0123456789</p>
                            </div>
                            <div className={styles.contactItem}>
                                -<FaPhoneAlt />:<p>19000000 (9:00 - 22:00)</p>
                            </div>
                            <div className={styles.contactItem}>
                                -<IoMdMail />:<p>support@group5.vn</p>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default Footer;
