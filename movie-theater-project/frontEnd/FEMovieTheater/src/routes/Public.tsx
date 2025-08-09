import { lazy } from "react";
import { Outlet, Route } from "react-router-dom";
import { PublicRoute } from "./Route.tsx";

const PromotionsPage = lazy(
  () =>
    import(
      /* webpackChunkName: "promotions-page", webpackPrefetch: true */
      "../pages/PublicPage/PromotionsPage.tsx"
    )
);
const HomePage = lazy(
  () =>
    import(
      /* webpackChunkName: "home-page", webpackPrefetch: true */
      "../pages/PublicPage/HomePage.tsx"
    )
);
const MovieListPage = lazy(
  () =>
    import(
      /* webpackChunkName: "movie-list-page", webpackPrefetch: true */
      "../pages/PublicPage/MovieListPage.tsx"
    )
);
const Introduction = lazy(
  () =>
    import(
      /* webpackChunkName: "introduction-page", webpackPrefetch: true */
      "../pages/PublicPage/Introduction.tsx"
    )
);
const FoodComboPage = lazy(
  () =>
    import(
      /* webpackChunkName: "food-combo-page", webpackPrefetch: true */
      "../pages/PublicPage/FoodComboPage.tsx"
    )
);
const MovieDetailPage = lazy(
  () =>
    import(
      /* webpackChunkName: "movie-detail-page", webpackPrefetch: true */
      "../pages/PublicPage/MovieDetailPage.tsx"
    )
);
const NotFoundPage = lazy(
  () =>
    import(
      /* webpackChunkName: "404-page", webpackPrefetch: false */
      "../pages/PublicPage/404Page.tsx"
    )
);
const EventPage = lazy(
  () =>
    import(
      /* webpackChunkName: "event-page", webpackPrefetch: true */
      "../pages/PublicPage/EventPage.tsx"
    )
);
const FeedbackHistoryPage = lazy(
  () => import(
    /* webpackChunkName: "feedback-history-page", webpackPrefetch: true */
    "../pages/MemberPage/FeedbackHistoryPage.tsx"
  )
);
const PublicTicketPage = lazy(
  () =>
    import(
      /* webpackChunkName: "public-ticket-page", webpackPrefetch: true */
      "../pages/PublicTicketPage"
    )
);

export const PublicEndpoint = (
  <Route element={<PublicRoute element={<Outlet />} />}>
    <Route path="/" element={<HomePage />} />
    <Route path="/home" element={<HomePage />} />
    <Route path="/about-us" element={<Introduction />} />
    <Route path="/movies" element={<MovieListPage />} />
    <Route path="/movie/:id" element={<MovieDetailPage />} />
    <Route path="/foods-combos" element={<FoodComboPage />} />
    <Route path="/promotions" element={<PromotionsPage />} />
    <Route path="/event" element={<EventPage />} />
    <Route path="/feedback-history" element={<FeedbackHistoryPage />} />
    <Route path="/ticket/:bookingId" element={<PublicTicketPage />} />
    <Route path="*" element={<NotFoundPage />} />
  </Route>
);
