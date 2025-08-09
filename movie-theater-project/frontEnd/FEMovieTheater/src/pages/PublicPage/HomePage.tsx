import React, { useState } from "react";
import "swiper/css";
import "swiper/css/pagination";
import { MainBanner } from "../../components/Movie/Banner.tsx";
import {
  MovieList,
  NowShowing,
} from "../../components/Movie/MovieList/MovieList.tsx";
import ShortBlogList from "../../components/Blog/Blog.tsx";
import { ComponentTitle } from "../../components/common/Text.tsx";
import UserLayout from "../../layouts/UserLayout/UserLayout.tsx";
import { MainSearchBar } from "../../components/common/Input.tsx";
import {
  SelectMovieType,
  SelectNewsType,
} from "../../components/common/OptionToggle.tsx";
import { FloatingButton } from "../../components/common/Button.tsx";
import ChatWidget from "../../components/common/ChatWidget";

const HomePage: React.FC = () => {
  const [viewMovieType, setMovieViewType] = useState<"UpComing" | "ComingSoon">(
    "UpComing"
  );
  const [viewNewsType, setNewsViewType] = useState<"Blog" | "News">("Blog");

  return (
    <UserLayout
      children={
        <>
          <MainBanner />
          <MainSearchBar />
          <ComponentTitle text={"Today's Showtimes"} />
          <NowShowing />

          <ComponentTitle text={"Our Movies"} />
          <SelectMovieType
            value={viewMovieType}
            setValue={setMovieViewType}
            label1={"Now Showing"}
            label2={"Coming soon"}
          />
          <MovieList
            pageSize={4}
            listType={"Banner"}
            viewType={viewMovieType}
          />

          <div
            style={{
              display: "flex",
              backgroundColor: "rgb(52 52 177)",
              padding: "50px 100px",
              width: "100%",
              gap: "100px",
            }}
          >
            <img
              src="https://media.timeout.com/images/105819546/image.jpg"
              alt="baner"
              style={{
                objectFit: "cover",
                width: "30%",
                borderTopLeftRadius: "20px",
                borderBottomLeftRadius: "20px",
              }}
            />
            <div
              style={{
                width: "70%",
              }}
            >
              <h3
                style={{
                  color: "#ffbf45",
                  fontSize: "30px",
                  paddingBottom: "30px",
                }}
              >
                Movie Theater
              </h3>
              <p
                style={{
                  color: "#f3f3f3",
                  fontSize: "20px",
                  fontWeight: "100",
                  textAlign: "justify",
                  marginBottom: "20px",
                }}
              >
                Welcome to movietheater – your trusted online ticketing platform
                for an unforgettable cinema experience. With movietheater,
                booking movie tickets has never been easier. Browse the latest
                films, check showtimes, and reserve your favorite seats in just
                a few simple steps. Our platform is designed for convenience,
                giving you quick access to exclusive promotions, detailed movie
                info, and a smooth, secure checkout process.
              </p>
              <p
                style={{
                  color: "#f3f3f3",
                  fontSize: "20px",
                  fontWeight: "100",
                  textAlign: "justify",
                  marginBottom: "20px",
                }}
              >
                Whether you're planning a night out, a weekend family trip, or a
                last-minute movie plan, movietheater is here to help. You can
                also explore snack combos, manage your bookings with ease, and
                enjoy a personalized experience every time you visit. We're
                committed to making every moment at the movies more enjoyable.
              </p>
              <p
                style={{
                  color: "#f3f3f3",
                  fontSize: "20px",
                  fontWeight: "100",
                  textAlign: "justify",
                }}
              >
                Stay updated with upcoming releases, special screenings, and
                member-only rewards. Skip the long lines, save time, and dive
                straight into the world of entertainment. movietheater is not
                just a booking site – it’s your companion for every movie
                journey. Experience cinema the smart way, with movietheater.
              </p>
            </div>
          </div>

          <ComponentTitle text={"News & Blogs"} />
          <SelectNewsType
            value={viewNewsType}
            setValue={setNewsViewType}
            label2={"News"}
            label1={"Blog"}
          />
          <ShortBlogList viewNews={viewNewsType} />
          <FloatingButton />
          <ChatWidget />
        </>
      }
    />
  );
};

export default HomePage;
