import React, { useEffect, useState } from "react";
import styles from "./module-css/Navbar.module.css";
import { useNavigate } from "react-router-dom";
import { useAuthContext } from "../../context/AuthContext.tsx";
import { Avatar, Dropdown, MenuProps } from "antd";
import {
  FaRegUser,
  FaTicketAlt,
  FaHistory,
  FaCreditCard,
  FaSignOutAlt,
  FaGift,
  FaCommentDots,
} from "react-icons/fa";

import { UserOutlined } from "@ant-design/icons";
import { apiGetLoyaltyInfoByMe } from "../../apis/modules/apiLoyalty.ts";

const Navbar: React.FC = () => {
  const navigate = useNavigate();
  const { user, isAuthenticated, authLoading, handleLogout } = useAuthContext();
  const [loyaltyPoints, setLoyaltyPoints] = useState<number>(0);

  useEffect(() => {
    let timeoutId: number;

    if (!authLoading && isAuthenticated && user) {
      timeoutId = window.setTimeout(() => {
        apiGetLoyaltyInfoByMe()
          .then((res) => {
            if (res) {
              setLoyaltyPoints(res.currentPoints || res.loyaltyPoints || 0);
            }
          })
          .catch(() => {
            setLoyaltyPoints(0);
          });
      }, 500); // chờ 500ms mới gọi API
    }

    return () => clearTimeout(timeoutId);
  }, [authLoading, isAuthenticated, user]);

  const items: MenuProps["items"] = [
    {
      key: "1",
      label: (
        <a className={styles.liItem} onClick={() => navigate("/profile")}>
          <FaRegUser className={styles.liIcon} /> Profile
        </a>
      ),
    },
    // {
    //   key: "2",
    //   label: (
    //     <a className={styles.liItem} onClick={() => navigate("/my-ticket")}>
    //       <FaTicketAlt className={styles.liIcon} /> My Ticket
    //     </a>
    //   ),
    // },
    {
      key: "3",
      label: (
        <a
          className={styles.liItem}
          onClick={() => navigate("/booking-history")}
        >
          <FaHistory className={styles.liIcon} /> Booking History
        </a>
      ),
    },
    {
      key: "6",
      label: (
        <a className={styles.liItem} onClick={() => navigate("/history-point")}>
          <FaGift className={styles.liIcon} /> History Point
        </a>
      ),
    },
    {
      key: "feedback-history",
      label: (
        <a className={styles.liItem} onClick={() => navigate("/feedback-history")}>
          <FaCommentDots className={styles.liIcon} /> Feedback History
        </a>
      ),
    },
    // {
    //   key: "4",
    //   label: (
    //     <a className={styles.liItem} onClick={() => navigate("/payment")}>
    //       <FaCreditCard className={styles.liIcon} /> Payment
    //     </a>
    //   ),
    // },
    {
      key: "5",
      label: (
        <a
          className={styles.liItem}
          onClick={() => {
            handleLogout();
            navigate("/login");
          }}
        >
          <FaSignOutAlt className={styles.liIcon} /> Logout
        </a>
      ),
    },
  ];

  return (
    <>
      <div className={styles.headerNavbar}>
        <img
          className={styles.navbarImage}
          src={`https://res.cloudinary.com/dchh42alp/image/upload/v1748410876/cgmlunbwo9jjzpyxp9go.png`}
          alt={"logo"}
          onClick={() => navigate("/home")}
        />
        <ul className={styles.navbarItemList}>
          <li className={styles.navbarItem} onClick={() => navigate("/movies")}>
            Movies
          </li>
          <li className={styles.navbarItem} onClick={() => navigate("/event")}>
            Event
          </li>
          <li
            className={styles.navbarItem}
            onClick={() => navigate("/foods-combos")}
          >
            Food & Combos
          </li>
          <li
            className={styles.navbarItem}
            onClick={() => navigate("/promotions")}
          >
            Promotion
          </li>
        </ul>
        <div className={styles.authFrame}>
          {isAuthenticated ? (
            <div style={{ display: "flex", alignItems: "center", gap: "15px" }}>
              <h3 className={styles.welcomeText}>
                Welcome, {user?.fullName || "User"}
              </h3>

              <Dropdown
                menu={{ items }}
                trigger={["hover"]}
                transitionName={""}
                placement={"bottomRight"}
              >
                <button
                  className={styles.infoBtn}
                  style={{ display: "flex", alignItems: "center", gap: "10px" }}
                >
                  <div
                    style={{
                      border: "2px solid rgb(215, 215, 215)",
                      borderRadius: "100px",
                      display: "inline-block",
                    }}
                  >
                    <Avatar icon={<UserOutlined />} />
                  </div>

                  <div
                    style={{
                      width: "1px",
                      height: "20px",
                      backgroundColor: "rgb(234,234,234)",
                    }}
                  />
                  <FaGift style={{ color: "#ff7800", fontSize: "19px" }} />
                  <h4 style={{ color: "#626262" }}>
                    {loyaltyPoints} Point{loyaltyPoints !== 1 ? "s" : ""}
                  </h4>
                </button>
              </Dropdown>
            </div>
          ) : (
            <>
              <button
                className={styles.authBtn}
                onClick={() => {
                  navigate("/login");
                }}
              >
                Login
              </button>
              <button
                className={styles.authBtn}
                onClick={() => {
                  navigate("/register");
                }}
              >
                Register
              </button>
            </>
          )}
        </div>
      </div>
    </>
  );
};

export default Navbar;
