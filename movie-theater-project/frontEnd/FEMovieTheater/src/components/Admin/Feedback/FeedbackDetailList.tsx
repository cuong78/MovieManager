import React, { useEffect, useState } from "react";
import {
  Card,
  List,
  Rate,
  Spin,
  Empty,
  Avatar,
  Pagination,
  Select,
  DatePicker,
  Button,
  Switch,
} from "antd";
import {
  apiGetMovieFeedbackDetail,
  apiHideFeedback,
  apiUnhideFeedback,
  apiReplyToFeedback,
  apiDeleteReplyToFeedback,
} from "../../../apis";
import { UserOutlined } from "@ant-design/icons";
import dayjs, { Dayjs } from "dayjs";
import axios from "axios";

interface Feedback {
  id: number;
  userId: number;
  movieId: number;
  bookingId: string;
  rating: number;
  comment: string;
  adminReply: string | null;
  hidden: boolean;
  createdAt: string;
}

interface FeedbackDetailListProps {
  movieId?: number;
}

const PAGE_SIZE = 10;

const FeedbackDetailList: React.FC<FeedbackDetailListProps> = ({ movieId }) => {
  const [feedbacks, setFeedbacks] = useState<Feedback[]>([]);
  const [loading, setLoading] = useState(false);
  const [currentPage, setCurrentPage] = useState(1);
  const [totalItems, setTotalItems] = useState(0);
  const [rating, setRating] = useState<number | undefined>(undefined);
  const [fromDate, setFromDate] = useState<Dayjs | null>(null);
  const [toDate, setToDate] = useState<Dayjs | null>(null);
  const [usernames, setUsernames] = useState<Record<number, string>>({});
  const [loadingHide, setLoadingHide] = useState<number | null>(null);
  const [replyingId, setReplyingId] = useState<number | null>(null);
  const [replyValue, setReplyValue] = useState<string>("");
  const [loadingReply, setLoadingReply] = useState<number | null>(null);
  const [loadingDeleteReply, setLoadingDeleteReply] = useState<number | null>(
    null
  );

  const fetchFeedbacks = async (page = 1) => {
    if (!movieId) return;
    setLoading(true);
    try {
      const filter = {
        rating: rating || "",
        fromDate: fromDate ? fromDate.format("YYYY-MM-DD") : "",
        toDate: toDate ? toDate.format("YYYY-MM-DD") : "",
      };
      const res = await apiGetMovieFeedbackDetail(
        movieId,
        page - 1,
        PAGE_SIZE,
        filter
      );
      if (res?.statusCode === 200 && res.data) {
        setFeedbacks(res.data.content || []);
        setTotalItems(res.data.totalItems || 0);
      } else {
        setFeedbacks([]);
        setTotalItems(0);
      }
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchFeedbacks(currentPage);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [movieId, currentPage]);

  useEffect(() => {
    // Fetch usernames for all unique userIds in feedbacks
    const uniqueUserIds = Array.from(new Set(feedbacks.map((fb) => fb.userId)));
    uniqueUserIds.forEach(async (userId) => {
      if (!usernames[userId]) {
        try {
          const res = await axios.get(
            `http://76.13.212.30:6868/users/${userId}/username`
          );
          if (res.data?.statusCode === 200 && res.data.data) {
            setUsernames((prev) => ({ ...prev, [userId]: res.data.data }));
          }
        } catch {
          setUsernames((prev) => ({ ...prev, [userId]: `User ${userId}` }));
        }
      }
    });
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [feedbacks]);

  // Remove filter button, trigger filter on change
  useEffect(() => {
    setCurrentPage(1);
    fetchFeedbacks(1);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [rating, fromDate, toDate, movieId]);

  const handleToggleHide = async (feedback: Feedback) => {
    setLoadingHide(feedback.id);
    try {
      if (feedback.hidden) {
        await apiUnhideFeedback(feedback.id);
      } else {
        await apiHideFeedback(feedback.id);
      }
      // Refresh feedbacks after toggle
      fetchFeedbacks(currentPage);
    } finally {
      setLoadingHide(null);
    }
  };

  const handleReply = async (feedback: Feedback) => {
    setLoadingReply(feedback.id);
    try {
      await apiReplyToFeedback(feedback.id, { reply: replyValue });
      setReplyingId(null);
      setReplyValue("");
      fetchFeedbacks(currentPage);
    } finally {
      setLoadingReply(null);
    }
  };
  const handleDeleteReply = async (feedback: Feedback) => {
    setLoadingDeleteReply(feedback.id);
    try {
      await apiDeleteReplyToFeedback(feedback.id);
      fetchFeedbacks(currentPage);
    } finally {
      setLoadingDeleteReply(null);
    }
  };

  return (
    <div style={{ maxWidth: 900, margin: "0 auto", padding: 24 }}>
      <div style={{ fontWeight: 600, fontSize: 22, marginBottom: 24 }}>
        Danh sách feedback phim
      </div>
      <Card style={{ marginBottom: 24 }}>
        <div
          style={{
            display: "flex",
            gap: 16,
            flexWrap: "wrap",
            alignItems: "center",
          }}
        >
          <Select
            allowClear
            placeholder={
              <span>
                <Rate disabled value={0} count={1} /> Tất cả
              </span>
            }
            style={{ width: 160 }}
            value={rating}
            onChange={setRating}
            popupRender={(menu) => (
              <div>
                <div
                  style={{ padding: "8px 12px", cursor: "pointer" }}
                  onClick={(e) => {
                    setRating(undefined);
                    e.stopPropagation();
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
          <DatePicker
            placeholder="Từ ngày"
            value={fromDate}
            onChange={setFromDate}
            style={{ width: 140 }}
            allowClear
          />
          <DatePicker
            placeholder="Đến ngày"
            value={toDate}
            onChange={setToDate}
            style={{ width: 140 }}
            allowClear
          />
        </div>
      </Card>
      <Card styles={{ body: { padding: 0 } }}>
        {loading ? (
          <Spin style={{ display: "block", margin: "40px auto" }} />
        ) : feedbacks.length === 0 ? (
          <Empty
            description="Không có feedback nào cho phim này"
            style={{ margin: "40px 0" }}
          />
        ) : (
          <>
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
                >
                  <List.Item.Meta
                    avatar={<Avatar icon={<UserOutlined />} />}
                    title={
                      <span style={{ fontWeight: 500 }}>
                        {usernames[item.userId] || `User #${item.userId}`}
                      </span>
                    }
                    description={
                      <span style={{ color: "#888" }}>
                        {dayjs(item.createdAt).format("DD/MM/YYYY HH:mm")}
                      </span>
                    }
                  />
                  <div
                    style={{
                      display: "flex",
                      justifyContent: "space-between",
                      alignItems: "center",
                      gap: 12,
                      marginTop: 8,
                    }}
                  >
                    <div
                      style={{ display: "flex", alignItems: "center", gap: 12 }}
                    >
                      <Rate
                        disabled
                        value={item.rating}
                        style={{ fontSize: 16, marginRight: 8 }}
                      />
                      <span style={{ fontWeight: 500 }}>
                        {item.comment || <i>(Không có nhận xét)</i>}
                      </span>
                    </div>
                    <div
                      style={{
                        display: "flex",
                        flexDirection: "column",
                        alignItems: "flex-end",
                        gap: 8,
                      }}
                    >
                      {item.adminReply ? (
                        <>
                          <Button
                            size="small"
                            danger
                            loading={loadingDeleteReply === item.id}
                            style={{ marginBottom: 4 }}
                            onClick={() => handleDeleteReply(item)}
                          >
                            Delete Reply
                          </Button>
                          <Button
                            size="small"
                            type="primary"
                            onClick={() => {
                              setReplyingId(item.id);
                              setReplyValue(item.adminReply || "");
                            }}
                            style={{ marginBottom: 4 }}
                          >
                            Edit Reply
                          </Button>
                        </>
                      ) : (
                        <Button
                          size="small"
                          type="primary"
                          onClick={() => {
                            setReplyingId(item.id);
                            setReplyValue("");
                          }}
                          style={{ marginBottom: 4 }}
                        >
                          Reply
                        </Button>
                      )}
                      <Switch
                        checked={!item.hidden}
                        checkedChildren="ACTIVE"
                        unCheckedChildren="HIDE"
                        loading={loadingHide === item.id}
                        onChange={() => handleToggleHide(item)}
                        style={{
                          minWidth: 80,
                          background: !item.hidden ? "#1677ff" : "#ff4d4f",
                        }}
                      />
                    </div>
                  </div>
                  {replyingId === item.id ? (
                    <div
                      style={{
                        marginTop: 12,
                        display: "flex",
                        gap: 8,
                        alignItems: "center",
                      }}
                    >
                      <input
                        value={replyValue}
                        onChange={(e) => setReplyValue(e.target.value)}
                        style={{
                          flex: 1,
                          padding: "6px 12px",
                          borderRadius: 6,
                          border: "1px solid #d9d9d9",
                        }}
                        placeholder="Nhập phản hồi admin..."
                        disabled={loadingReply === item.id}
                      />
                      <Button
                        type="primary"
                        size="small"
                        loading={loadingReply === item.id}
                        onClick={() => handleReply(item)}
                        disabled={!replyValue.trim()}
                      >
                        Lưu
                      </Button>
                      <Button
                        size="small"
                        onClick={() => setReplyingId(null)}
                        disabled={loadingReply === item.id}
                      >
                        Hủy
                      </Button>
                    </div>
                  ) : (
                    item.adminReply && (
                      <div
                        style={{
                          marginTop: 8,
                          color: "#1890ff",
                          fontStyle: "italic",
                        }}
                      >
                        Phản hồi từ admin: {item.adminReply}
                      </div>
                    )
                  )}
                </List.Item>
              )}
            />
            <Pagination
              style={{ marginTop: 24, textAlign: "center" }}
              current={currentPage}
              pageSize={PAGE_SIZE}
              total={totalItems}
              onChange={setCurrentPage}
              showSizeChanger={false}
            />
          </>
        )}
      </Card>
    </div>
  );
};

export default FeedbackDetailList;
