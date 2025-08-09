import React, { useEffect, useState } from "react";
import { Card, List, Rate, Spin, Empty, Avatar, Pagination } from "antd";
import { apiGetMyFeedbacks, apiGetMovieDetailById } from "../../apis";
import { useNavigate } from "react-router-dom";
import UserLayout from "../../layouts/UserLayout/UserLayout";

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

interface MovieDetail {
  movieId: number;
  title: string;
  posterUrl: string;
}

const PAGE_SIZE = 10;

const FeedbackHistoryPage: React.FC = () => {
  const [feedbacks, setFeedbacks] = useState<Feedback[]>([]);
  const [loading, setLoading] = useState(false);
  const [movies, setMovies] = useState<Record<number, MovieDetail>>({});
  const [currentPage, setCurrentPage] = useState(1);
  const [totalItems, setTotalItems] = useState(0);
  const navigate = useNavigate();

  useEffect(() => {
    const fetchFeedbacks = async () => {
      setLoading(true);
      try {
        const res = await apiGetMyFeedbacks(currentPage - 1, PAGE_SIZE);
        console.log("DEBUG FEEDBACK RESPONSE:", res);
        const content = res?.content;
        console.log("DEBUG content RESPONSE:", content);

        const total = res?.totalItems;
        console.log("DEBUG total RESPONSE:", total);

        if (Array.isArray(content)) {
          setFeedbacks(content);
          setTotalItems(total || 0);
        } else {
          setFeedbacks([]);
          setTotalItems(0);
        }
      } finally {
        setLoading(false);
      }
    };
    fetchFeedbacks();
  }, [currentPage]);

  useEffect(() => {
    // Fetch movie details for all unique movieIds
    const uniqueMovieIds = Array.from(
      new Set(feedbacks.map((fb) => fb.movieId))
    );
    uniqueMovieIds.forEach(async (movieId) => {
      if (!movies[movieId]) {
        const res = await apiGetMovieDetailById(String(movieId));
        if (res) {
          setMovies((prev) => ({
            ...prev,
            [movieId]: {
              movieId: Number(res.movieId),
              title: res.title,
              posterUrl: res.posterUrl,
            },
          }));
        }
      }
    });
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [feedbacks]);

  return (
    <UserLayout>
      <div style={{ maxWidth: 800, margin: "40px auto" }}>
        <Card
          title={
            <span style={{ fontWeight: 600, fontSize: 20 }}>
              Lịch sử đánh giá của bạn
            </span>
          }
        >
          {loading ? (
            <Spin style={{ display: "block", margin: "40px auto" }} />
          ) : feedbacks.length === 0 ? (
            <Empty description="Bạn chưa có đánh giá nào" />
          ) : (
            <>
              <List
                itemLayout="vertical"
                dataSource={feedbacks}
                renderItem={(item) => (
                  <List.Item
                    key={item.id}
                    style={{
                      borderBottom: "1px solid #f0f0f0",
                      cursor: "pointer",
                      borderRadius: 12,
                      transition: "background 0.2s",
                      marginBottom: 8,
                    }}
                    onClick={() => navigate(`/movie/${item.movieId}`)}
                    className="feedback-history-item"
                  >
                    <List.Item.Meta
                      avatar={
                        movies[item.movieId]?.posterUrl ? (
                          <Avatar
                            shape="square"
                            size={64}
                            src={movies[item.movieId].posterUrl}
                          />
                        ) : (
                          <Avatar
                            shape="square"
                            size={64}
                            style={{ background: "#eee" }}
                          >
                            ?
                          </Avatar>
                        )
                      }
                      title={
                        <span style={{ fontWeight: 500, fontSize: 17 }}>
                          {movies[item.movieId]?.title ||
                            `Phim #${item.movieId}`}
                        </span>
                      }
                      description={
                        <span style={{ color: "#888" }}>
                          {new Date(item.createdAt).toLocaleString("vi-VN")}
                        </span>
                      }
                    />
                    <div style={{ marginTop: 8, fontSize: 15 }}>
                      <Rate
                        disabled
                        value={item.rating}
                        style={{ fontSize: 16, marginRight: 8 }}
                      />
                      {item.comment || <i>(Không có nhận xét)</i>}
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
    </UserLayout>
  );
};

export default FeedbackHistoryPage;
