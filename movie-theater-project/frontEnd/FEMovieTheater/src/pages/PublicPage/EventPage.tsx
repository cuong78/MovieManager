import React, { useEffect, useState } from "react";
import { Tabs, Spin, Empty, Card, Pagination } from "antd";
import {
  apiGetNowShowingBlogs,
  apiGetComingSoonBlogs,
  apiGetReviewBlogs,
} from "../../apis/modules/apiBlog.ts";
import { BlogPagination } from "../../interfaces/modules/blog.ts";
import UserLayout from "../../layouts/UserLayout/UserLayout";
import { ComponentTitle } from "../../components/common/Text.tsx";
import { useNavigate } from "react-router-dom";

const tabItems = [
  { key: "now-showing", label: "Now Showing", fetcher: apiGetNowShowingBlogs },
  { key: "coming-soon", label: "Coming Soon", fetcher: apiGetComingSoonBlogs },
  { key: "reviews", label: "Reviews", fetcher: apiGetReviewBlogs },
];

const EventPage: React.FC = () => {
  const navigate = useNavigate();
  const [activeKey, setActiveKey] = useState("now-showing");
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState<BlogPagination | null>(null);
  const [page, setPage] = useState(1);
  const [size] = useState(6);

  const fetchData = async (key = activeKey, pageNum = page) => {
    if (!key) return;
    setLoading(true);
    try {
      const tab = tabItems.find((t) => t.key === key)!;
      const res = await tab.fetcher(pageNum, size);
      setData(res);
    } catch {
      setData(null);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (activeKey) {
      fetchData(activeKey, 1).then();
      setPage(1);
    }
  }, [activeKey]);

  const onTabChange = (key: string) => {
    setActiveKey(key);
  };

  const onPageChange = (p: number) => {
    setPage(p);
    fetchData(activeKey, p).then();
  };

  return (
    <UserLayout>
      <div style={{ maxWidth: 1100, margin: "0 auto", padding: 24 }}>
        <p
          style={{
            display: "flex",
            gap: "5px",
            fontFamily: "roboto",
            alignItems: "center",
          }}
        >
          <a onClick={() => navigate("/home")} style={{ color: "#0050bf" }}>
            Home
          </a>
          <span> {"»"} </span>
          <span>Movie Blog</span>
        </p>
        <ComponentTitle text={"Movie Blog"} />
        <Tabs
          activeKey={activeKey}
          onChange={onTabChange}
          items={tabItems.map((tab) => ({ key: tab.key, label: tab.label }))}
        />
        {loading ? (
          <Spin style={{ display: "block", margin: "40px auto" }} />
        ) : data && data.data.length ? (
          <>
            <div
              style={{
                display: "flex",
                flexWrap: "wrap",
                gap: 24,
                justifyContent: "center",
              }}
            >
              {data.data.map((blog, idx) => (
                <Card
                  key={idx}
                  hoverable
                  style={{ width: 320 }}
                  cover={
                    blog.urlToImage && (
                      <img
                        alt={blog.title}
                        src={blog.urlToImage}
                        style={{ height: 180, objectFit: "cover" }}
                      />
                    )
                  }
                  onClick={() => window.open(blog.url, "_blank")}
                >
                  <Card.Meta
                    title={blog.title}
                    description={
                      <>
                        <div
                          style={{
                            fontSize: 13,
                            color: "#888",
                            marginBottom: 4,
                          }}
                        >
                          {blog.sourceName} -{" "}
                          {new Date(blog.publishedAt).toLocaleDateString()}
                        </div>
                        <div style={{ fontSize: 15 }}>{blog.description}</div>
                      </>
                    }
                  />
                </Card>
              ))}
            </div>
            <Pagination
              style={{
                margin: "32px auto 0",
                display: "flex",
                justifyContent: "center",
              }}
              current={page}
              pageSize={size}
              total={data.total}
              onChange={onPageChange}
              showSizeChanger={false}
            />
          </>
        ) : (
          <Empty description="No blogs found" style={{ margin: "40px auto" }} />
        )}
      </div>
    </UserLayout>
  );
};

export default EventPage;
