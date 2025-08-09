import React, { useEffect, useState } from "react";
import { List, Card, Rate, Spin, Empty, Avatar, Select } from "antd";
import { apiGetMovieFeedbacks } from "../../apis";
import { UserOutlined } from "@ant-design/icons";
import axios from "axios";

interface Feedback {
  id: number;
  userId: number;
  movieId: number;
  bookingId: string;
  rating: number;
  comment: string;
  hidden: boolean;
  fullName: string;
  createdAt: string;
  adminReply: string;
}

interface FeedbackListProps {
  movieId: string | number;
}

const FeedbackList: React.FC<FeedbackListProps> = ({ movieId }) => {
  const [feedbacks, setFeedbacks] = useState<Feedback[]>([]);
  const [loading, setLoading] = useState(false);
  const [usernames, setUsernames] = useState<Record<number, string>>({});
  const [selectedRating, setSelectedRating] = useState<number | undefined>(
    undefined
  );

  const [selectOpen, setSelectOpen] = useState(false);

  useEffect(() => {
    const fetchFeedbacks = async () => {
      setLoading(true);
      try {
        console.log(
          "[FeedbackList] Fetching feedbacks for movieId:",
          movieId,
          "rating:",
          selectedRating
        );
        const res = await apiGetMovieFeedbacks(
          Number(movieId),
          0,
          5,
          selectedRating
        );
        console.log("[FeedbackList] API response:", res);
        if (
          res?.statusCode === 200 &&
          res.data &&
          Array.isArray(res.data.content)
        ) {
          console.log("[FeedbackList] Feedback content:", res.data.content);
          setFeedbacks(res.data.content);
        } else {
          console.log(
            "[FeedbackList] No feedbacks found or wrong data structure:",
            res?.data
          );
          setFeedbacks([]);
        }
      } catch (err) {
        console.error("[FeedbackList] Error fetching feedbacks:", err);
        setFeedbacks([]);
      } finally {
        setLoading(false);
      }
    };
    if (movieId) fetchFeedbacks();
  }, [movieId, selectedRating]);

  return (
    <Card title="Đánh giá của khách hàng" style={{ marginTop: 32 }}>
      {/* Đã bỏ ô tìm kiếm feedback ở đây */}
      <div style={{ marginBottom: 16, textAlign: "left" }}>
        <Select
          allowClear
          placeholder={
            <span>
              <Rate disabled value={0} count={1} /> Tất cả
            </span>
          }
          style={{ width: 180 }}
          value={selectedRating}
          open={selectOpen}
          onDropdownVisibleChange={setSelectOpen}
          onChange={(value) => {
            setSelectedRating(value);
            if (value) setSelectOpen(false); // Đóng khi chọn 1-5 sao
          }}
          dropdownRender={(menu) => (
            <div>
              <div
                style={{ padding: "8px 12px", cursor: "pointer" }}
                onClick={(e) => {
                  setSelectedRating(undefined);
                  e.stopPropagation();
                  setSelectOpen(true); // Giữ dropdown mở khi chọn Tất cả
                }}
              >
                <Rate disabled value={0} count={1} /> Tất cả
              </div>
              {menu}
            </div>
          )}
        >
          {[1, 2, 3, 4, 5].map((star) => (
            <Select.Option key={star} value={star}>
              <Rate disabled value={star} count={5} />
            </Select.Option>
          ))}
        </Select>
      </div>
      {loading ? (
        <Spin style={{ display: "block", margin: "40px auto" }} />
      ) : feedbacks.length === 0 ? (
        <Empty description="Chưa có đánh giá nào cho phim này" />
      ) : (
        <List
          itemLayout="vertical"
          dataSource={feedbacks}
          renderItem={(item) => (
            <List.Item
              key={item.id}
              style={{
                background: "#fafcff",
                borderRadius: 12,
                marginBottom: 18,
                boxShadow: "0 2px 8px rgba(0,0,0,0.03)",
                border: "1px solid #f0f0f0",
                padding: 18,
                transition: "box-shadow 0.2s, background 0.2s",
                cursor: "default",
              }}
              className="feedback-list-item"
            >
              <List.Item.Meta
                avatar={<Avatar icon={<UserOutlined />} />}
                title={
                  <>
                    <span style={{ fontWeight: 500, marginRight: 8 }}>
                      {item.fullName}
                    </span>
                    <Rate
                      disabled
                      value={item.rating}
                      style={{ fontSize: 16 }}
                    />
                  </>
                }
                description={
                  <span style={{ color: "#888" }}>
                    {new Date(item.createdAt).toLocaleString("vi-VN")}
                  </span>
                }
              />
              <div style={{ marginTop: 14, marginBottom: 6 }}>
                <div
                  style={{
                    background: "#fff",
                    border: "1px solid #e6e6e6",
                    borderRadius: 8,
                    padding: "10px 16px",
                    color: "#222",
                    fontSize: 15,
                    fontWeight: 400,
                    boxShadow: "0 1px 4px rgba(0,0,0,0.03)",
                  }}
                >
                  {item.comment || <i>(Không có nhận xét)</i>}
                </div>
              </div>
              {item.adminReply && (
                <div
                  style={{
                    marginTop: 8,
                    color: "#1890ff",
                    fontStyle: "italic",
                  }}
                >
                  Phản hồi từ admin: {item.adminReply}
                </div>
              )}
            </List.Item>
          )}
        />
      )}
    </Card>
  );
};

export default FeedbackList;
