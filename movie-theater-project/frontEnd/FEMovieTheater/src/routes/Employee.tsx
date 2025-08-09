import { Outlet, Route } from "react-router-dom";
import { ProtectedRoute } from "./Route.tsx";
import { lazy } from "react";
import OnlyFoodBookingPage from "../pages/BookingPage/OnlyFoodBookingPage.tsx";
import ScanTicketPage from "../pages/EmployeePage/ScanTicketPage";

const EmployeeProfilePage = lazy(
  () =>
    import(
      /* webpackChunkName: "employee-profile-page", webpackPrefetch: true */
      "../pages/EmployeePage/ProfilePage.tsx"
    )
);

const PaymentResultPage = lazy(
  () =>
    import(
      /* webpackChunkName: "member-payment-page", webpackPrefetch: true */
      "../pages/BookingPage/PaymentResultPage.tsx"
    )
);

const MovieDetailPage = lazy(
  () =>
    import(
      /* webpackChunkName: "movie-detail-page", webpackPrefetch: true */
      "../pages/PublicPage/MovieDetailPage.tsx"
    )
);

const SeatAndFoodPage = lazy(
  () =>
    import(
      /* webpackChunkName: "seat-food-page", webpackPrefetch: true */
      "../pages/BookingPage/SeatAndFoodPage.tsx"
    )
);

const ConfirmBookingPage = lazy(
  () =>
    import(
      /* webpackChunkName: "confirm-booking-page", webpackPrefetch: true */
      "../pages/BookingPage/ConfirmBookingPage.tsx"
    )
);

const ConfirmFoodOnlyBookingPage = lazy(
  () =>
    import(
      /* webpackChunkName: "confirm-food-only-booking-page", webpackPrefetch: true */
      "../pages/BookingPage/ConfirmFoodOnlyBookingPage.tsx"
    )
);

const EmployeeHomePage = lazy(
  () =>
    import(
      /* webpackChunkName: "employee-home-page", webpackPrefetch: true */
      "../pages/EmployeePage/EmployeeHomePage.tsx"
    )
);

const MySchedulePageWithHeader = lazy(
  () =>
    import(
      /* webpackChunkName: "my-schedule-page", webpackPrefetch: true */
      "../pages/EmployeePage/MySchedulePageWithHeader.tsx"
    )
);

export const EmployeeEndpoint = (
  <Route path={"employee"} element={<ProtectedRoute element={<Outlet />} />}>
    <Route path="" element={<EmployeeHomePage />} />
    <Route path="profile" element={<EmployeeProfilePage />} />
    <Route path="select-movie" element={<EmployeeHomePage />} />
    <Route path="movie/:id" element={<MovieDetailPage />} />
    <Route
      path="booking/select-seat/:movieId/:showtimeId"
      element={<SeatAndFoodPage />}
    />
    <Route path="booking/food-only" element={<OnlyFoodBookingPage />} />
    <Route
      path="booking/confirm/:movieId/:showtimeId"
      element={<ConfirmBookingPage />}
    />
    <Route
      path="booking/confirm-booking-food-only"
      element={<ConfirmFoodOnlyBookingPage />}
    />
    <Route path="booking-result-detail" element={<PaymentResultPage />} />
    <Route path="my-schedule" element={<MySchedulePageWithHeader />} />
    <Route path="scan-ticket" element={<ScanTicketPage />} />
  </Route>
);
