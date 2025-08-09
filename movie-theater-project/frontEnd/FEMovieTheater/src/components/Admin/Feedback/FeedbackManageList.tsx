import React, { useEffect, useState } from "react";
import { Card, Input, List, Avatar, Rate, Spin, Empty, Pagination } from "antd";
import { apiGetMovieFeedbackSummary } from "../../../apis";
import { apiGetMovieDetailById } from "../../../apis";
import { useNavigate } from "react-router-dom";

interface MovieSummary {
  movieId: number;
  movieTitle: string;
  averageRating: number;
  totalFeedbacks: number;
}

interface MoviePosterMap {
  [movieId: number]: string;
}

const PAGE_SIZE = 10;

const FeedbackManageList: React.FC = () => {
  const [keyword, setKeyword] = useState("");
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState<MovieSummary[]>([]);
  const [totalItems, setTotalItems] = useState(0);
  const [currentPage, setCurrentPage] = useState(1);
  const [posters, setPosters] = useState<MoviePosterMap>({});
  const navigate = useNavigate();

  useEffect(() => {
    const fetchData = async () => {
      setLoading(true);
      try {
        const res = await apiGetMovieFeedbackSummary(
          keyword,
          currentPage - 1,
          PAGE_SIZE
        );
        if (res?.statusCode === 200 && res.data) {
          setData(res.data.content || []);
          setTotalItems(res.data.totalItems || 0);
          // Fetch posters for all movies
          const ids = (res.data.content || []).map(
            (item: MovieSummary) => item.movieId
          );
          ids.forEach(async (id: number) => {
            if (!posters[id]) {
              const detail = await apiGetMovieDetailById(String(id));
              if (detail && detail.posterUrl) {
                setPosters((prev) => ({ ...prev, [id]: detail.posterUrl }));
              }
            }
          });
        } else {
          setData([]);
          setTotalItems(0);
        }
      } finally {
        setLoading(false);
      }
    };
    fetchData();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [keyword, currentPage]);

  return (
    <div style={{ maxWidth: 1100, margin: "0 auto", padding: 24 }}>
      <div style={{ fontWeight: 600, fontSize: 22, marginBottom: 24 }}>
        Quản lý feedback phim
      </div>
      <div style={{ marginBottom: 24 }}>
        <Input.Search
          placeholder="Tìm kiếm tên phim..."
          value={keyword}
          onChange={(e) => setKeyword(e.target.value)}
          onSearch={(v) => setKeyword(v)}
          style={{ width: 320 }}
          allowClear
        />
      </div>
      <Card bodyStyle={{ padding: 0 }}>
        {loading ? (
          <Spin style={{ display: "block", margin: "40px auto" }} />
        ) : data.length === 0 ? (
          <Empty
            description="Không có phim nào có feedback"
            style={{ margin: "40px 0" }}
          />
        ) : (
          <>
            <List
              itemLayout="horizontal"
              dataSource={data}
              renderItem={(item) => (
                <List.Item
                  style={{ borderBottom: "1px solid #f0f0f0", padding: 16 }}
                >
                  <List.Item.Meta
                    avatar={
                      posters[item.movieId] ? (
                        <Avatar
                          shape="square"
                          size={64}
                          src={posters[item.movieId]}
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
                      <span
                        style={{
                          fontWeight: 500,
                          fontSize: 17,
                          color: "#1677ff",
                          cursor: "pointer",
                        }}
                        onClick={() =>
                          navigate(`/admin/manage/feedback/${item.movieId}`)
                        }
                      >
                        {item.movieTitle}
                      </span>
                    }
                    description={
                      <>
                        <span style={{ marginRight: 16 }}>
                          <Rate
                            disabled
                            value={item.averageRating}
                            style={{ fontSize: 16 }}
                          />
                          <span style={{ marginLeft: 8, color: "#888" }}>
                            ({item.averageRating.toFixed(1)})
                          </span>
                        </span>
                        <span style={{ color: "#1890ff" }}>
                          Tổng feedback: {item.totalFeedbacks}
                        </span>
                      </>
                    }
                  />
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

export default FeedbackManageList;
