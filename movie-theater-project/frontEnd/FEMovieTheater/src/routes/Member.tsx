import { Outlet, Route } from "react-router-dom";
import { ProtectedRoute } from "./Route.tsx";
import { lazy } from "react";

const PaymentResultPage = lazy(
  () =>
    import(
      /* webpackChunkName: "member-payment-page", webpackPrefetch: true */
      "../pages/BookingPage/PaymentResultPage.tsx"
    )
);
const BookingHistoryPage = lazy(
  () =>
    import(
      /* webpackChunkName: "booking-history-page", webpackPrefetch: true */
      "../pages/BookingPage/BookingHitoryPage.tsx"
    )
);
const ProfilePage = lazy(
  () =>
    import(
      /* webpackChunkName: "profile-page", webpackPrefetch: true */
      "../pages/MemberPage/ProfilePage.tsx"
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
const HistoryPointPage = lazy(
  () =>
    import(
      /* webpackChunkName: "history-point-page", webpackPrefetch: true */
      "../pages/MemberPage/HistoryPointPage.tsx"
    )
);

export const MemberEndpoint = (
  <Route element={<ProtectedRoute element={<Outlet />} />}>
    <Route path="/profile" element={<ProfilePage />} />
    <Route
      path="/booking/select-seat/:movieId/:showtimeId"
      element={<SeatAndFoodPage />}
    />
    <Route
      path="/booking/confirm/:movieId/:showtimeId"
      element={<ConfirmBookingPage />}
    />
    <Route path="/booking-result-detail" element={<PaymentResultPage />} />
    <Route path="/booking-history" element={<BookingHistoryPage />} />
    <Route path="/history-point" element={<HistoryPointPage />} />
  </Route>
);
