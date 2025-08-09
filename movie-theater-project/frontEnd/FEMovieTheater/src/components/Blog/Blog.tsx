import React, { useEffect, useState } from "react";
import styles from "./Blog.module.css";
import { BlogPagination } from "../../interfaces/modules/blog.ts";
import {
  apiGetNowShowingBlogs,
  apiGetReviewBlogs,
} from "../../apis/modules/apiBlog.ts";

type Props = {
  viewNews: "Blog" | "News";
};

const ShortBlogList: React.FC<Props> = ({ viewNews }) => {
  const [blogs, setBlogs] = useState<BlogPagination | null>(null);
  const fetchData = async () => {
    let res;
    if (viewNews === "Blog") {
      res = await apiGetNowShowingBlogs(0, 4);
    } else {
      res = await apiGetReviewBlogs(0, 4);
    }
    if (res) {
      setBlogs(res);
    }
  };

  useEffect(() => {
    fetchData();
  }, [viewNews]);

  return (
    <div className={styles.blogListContainer}>
      <div className={styles.mainNewsSection}>
        {blogs && blogs.data.length >= 4 && (
          <>
            <img
              src={blogs.data[0].urlToImage}
              alt="MainBanner"
              className={styles.mainBanner}
              onClick={() => (window.location.href = blogs.data[0].url)}
            />
            <p className={styles.mainTitle}>{blogs.data[0].title}</p>
            {/*<p className={styles.subDescription}>{blogs.data[0].description}</p>*/}
            <div style={{ display: "flex", justifyContent: "end" }}></div>
          </>
        )}
      </div>
      <div className={styles.subNewsSection}>
        {blogs &&
          blogs.data.length >= 4 &&
          blogs.data.slice(1, 4).map((blog) => (
            <div
              key={blog.title}
              className={styles.subNewsItem}
              style={{ position: "relative" }}
              onClick={() => (window.location.href = blog.url)}
            >
              <img
                src={blog.urlToImage}
                alt={`SubBanner${blog.title}`}
                className={styles.subBanner}
              />
              <div>
                <a className={styles.subTitle}>{blog.title}</a>
                <p className={styles.subDescription}>{blog.description}</p>
                <div
                  style={{
                    position: "absolute",
                    right: "10px",
                    display: "flex",
                    bottom: "10px",
                  }}
                ></div>
              </div>
            </div>
          ))}
      </div>
    </div>
  );
};

export default ShortBlogList;
