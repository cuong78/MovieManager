import { Route, Outlet } from "react-router-dom";
import { ProtectedRoute, RequirePermission } from "./Route";
import { lazy } from "react";
import EmployeeProfilePage from "../pages/EmployeePage/ProfilePage.tsx";

const DashboardOverviewPage = lazy(
  () =>
    import(
      /* webpackChunkName: "dashboard-overview-page", webpackPrefetch: true */
      "../pages/AdminPage/DashboardPage/DashboardPage.tsx"
    )
);

const AnalyticsPage = lazy(
  () =>
    import(
      /* webpackChunkName: "analytics-page", webpackPrefetch: true */
      "../pages/AdminPage/DashboardPage/AnalyticsPage.tsx"
    )
);

const LoyaltyPage = lazy(
  () =>
    import(
      /* webpackChunkName: "loyalty-page", webpackPrefetch: true */
      "../pages/AdminPage/DashboardPage/LoyaltyPage.tsx"
    )
);

const ProductPerformancePage = lazy(
  () =>
    import(
      /* webpackChunkName: "product-performance-page", webpackPrefetch: true */
      "../pages/AdminPage/ProductPerformancePage/ProductPerformancePage.tsx"
    )
);

const ExpensePage = lazy(
  () =>
    import(
      /* webpackChunkName: "expense-page", webpackPrefetch: true */
      "../pages/AdminPage/DashboardPage/ExpensePage.tsx"
    )
);

const FinancialPage = lazy(
  () =>
    import(
      /* webpackChunkName: "financial-page", webpackPrefetch: true */
      "../pages/AdminPage/DashboardPage/FinancialPage.tsx"
    )
);

const MovieManagementPage = lazy(
  () =>
    import(
      /* webpackChunkName: "movie-management-page", webpackPrefetch: true */
      "../pages/AdminPage/MoviePage/MovieManagementPage.tsx"
    )
);
const PromotionManagementPage = lazy(
  () =>
    import(
      /* webpackChunkName: "promotion-management-page", webpackPrefetch: true */
      "../pages/AdminPage/PromotionPage/PromotionManagementPage.tsx"
    )
);
const UserManagementPage = lazy(
  () =>
    import(
      /* webpackChunkName: "user-management-page", webpackPrefetch: true */
      "../pages/AdminPage/UserPage/UserManagementPage.tsx"
    )
);
const EmployeeManagementPage = lazy(
  () =>
    import(
      /* webpackChunkName: "employee-management-page", webpackPrefetch: true */
      "../pages/AdminPage/EmployeePage/EmployeeManagementPage.tsx"
    )
);

const CinemaRoomManagementPage = lazy(
  () =>
    import(
      /* webpackChunkName: "cinema-room-management-page", webpackPrefetch: true */
      "../pages/AdminPage/CinemaRoomPage/CinemaRoomManagementPage.tsx"
    )
);

const ShowtimeManagementPage = lazy(
  () =>
    import(
      /* webpackChunkName: "showtime-management-page", webpackPrefetch: true */
      "../pages/AdminPage/ShowtimePage/ShowtimeManagementPage.tsx"
    )
);

const CouponManagementPage = lazy(
  () =>
    import(
      /* webpackChunkName: "coupon-management-page", webpackPrefetch: true */
      "../pages/AdminPage/CouponPage/CouponManagementPage.tsx"
    )
);

const FoodAndComboManagementPage = lazy(
  () =>
    import(
      /* webpackChunkName: "food-combo-management-page", webpackPrefetch: true */
      "../pages/AdminPage/FoodPage/FoodAndComboManagementPage.tsx"
    )
);
const RoleManagementPage = lazy(
  () =>
    import(
      /* webpackChunkName: "role-management-page", webpackPrefetch: true */
      "../pages/AdminPage/RolePage/RoleManagementPage.tsx"
    )
);
const PermissionManagementPage = lazy(
  () =>
    import(
      /* webpackChunkName: "permission-management-page", webpackPrefetch: true */
      "../pages/AdminPage/PermissionPage/PermissionManagementPage.tsx"
    )
);
const TransactionManagementPage = lazy(
  () =>
    import(
      /* webpackChunkName: "transaction-management-page", webpackPrefetch: true */
      "../pages/AdminPage/TransactionPage/TransactionManagementPage.tsx"
    )
);
const LoyaltyManagementPage = lazy(
  () =>
    import(
      /* webpackChunkName: "loyalty-management-page", webpackPrefetch: true */
      "../pages/AdminPage/LoyaltyPage/LoyaltyManagementPage.tsx"
    )
);

const PromotionReportPage = lazy(
  () =>
    import(
      /* webpackChunkName: "promotion-report-page", webpackPrefetch: true */
      "../pages/AdminPage/DashboardPage/PromotionReportPage"
    )
);
const FeedbackPage = lazy(
  () =>
    import(
      /* webpackChunkName: "feedback-management-page", webpackPrefetch: true */
      "../pages/AdminPage/FeedbackPage"
    )
);
const FeedbackDetailPage = lazy(
  () =>
    import(
      /* webpackChunkName: "feedback-detail-page", webpackPrefetch: true */
      "../pages/AdminPage/FeedbackDetailPage"
    )
);
const ShiftManagementPage = lazy(
  () =>
    import(
      /* webpackChunkName: "shift-management-page", webpackPrefetch: true */
      "../pages/AdminPage/EmployeePage/ShiftManagementPage.tsx"
    )
);
const SalaryManagementPage = lazy(
  () =>
    import(
      /* webpackChunkName: "salary-management-page", webpackPrefetch: true */
      "../pages/AdminPage/EmployeePage/SalaryManagementPage.tsx"
    )
);

export const ManageRoutes = (
  <Route path={"admin"} element={<ProtectedRoute element={<Outlet />} />}>
    <Route path="profile" element={<EmployeeProfilePage />} />
    <Route
      path="dashboard/revenue-report"
      element={
        <RequirePermission permission={"REPORT_VIEW"}>
          <DashboardOverviewPage />
        </RequirePermission>
      }
    />
    <Route
      path="dashboard/analytics-sale-trends"
      element={
        <RequirePermission permission={"REPORT_VIEW"}>
          <AnalyticsPage />
        </RequirePermission>
      }
    />
    <Route
      path="dashboard/loyalty"
      element={
        <RequirePermission permission={"REPORT_VIEW"}>
          <LoyaltyPage />
        </RequirePermission>
      }
    />
    <Route
      path="dashboard/analyze-product-performance"
      element={<ProductPerformancePage />}
    />
    <Route
      path="dashboard/expense-report"
      element={
        <RequirePermission permission={"REPORT_VIEW"}>
          <ExpensePage />
        </RequirePermission>
      }
    />
    <Route
      path="dashboard/financial-report"
      element={
        <RequirePermission permission={"REPORT_VIEW"}>
          <FinancialPage />
        </RequirePermission>
      }
    />
    <Route
      path="dashboard/promotion-report"
      element={
        <RequirePermission permission={"REPORT_VIEW"}>
          <PromotionReportPage />
        </RequirePermission>
      }
    />

    <Route
      path="manage/user"
      element={
        <RequirePermission permission={"USER_MANAGE"}>
          <UserManagementPage />
        </RequirePermission>
      }
    />

    <Route
      path="manage/movie"
      element={
        <RequirePermission permission={"MOVIE_MANAGE"}>
          <MovieManagementPage />
        </RequirePermission>
      }
    />

    <Route
      path="manage/promotion"
      element={
        <RequirePermission permission={"PROMOTION_MANAGE"}>
          <PromotionManagementPage />
        </RequirePermission>
      }
    />

    <Route
      path="manage/employee"
      element={
        <RequirePermission permission={"EMPLOYEE_MANAGE"}>
          <EmployeeManagementPage />
        </RequirePermission>
      }
    />

    <Route
      path="manage/coupon"
      element={
        <RequirePermission permission={"COUPON_MANAGE"}>
          <CouponManagementPage />
        </RequirePermission>
      }
    />

    <Route
      path="manage/cinema-room"
      element={
        <RequirePermission permission={"CINEMAROOM_MANAGE"}>
          <CinemaRoomManagementPage />
        </RequirePermission>
      }
    />

    <Route
      path="manage/showtime"
      element={
        <RequirePermission permission={"SHOWTIME_MANAGE"}>
          <ShowtimeManagementPage />
        </RequirePermission>
      }
    />

    <Route
      path="manage/food"
      element={
        <RequirePermission permission={"FOOD_MANAGE"}>
          <FoodAndComboManagementPage />
        </RequirePermission>
      }
    />
    <Route
      path="manage/role"
      element={
        <RequirePermission permission={"ROLE_MANAGE"}>
          <RoleManagementPage />
        </RequirePermission>
      }
    />
    <Route
      path="manage/permission"
      element={
        <RequirePermission permission={"PERMISSION_MANAGE"}>
          <PermissionManagementPage />
        </RequirePermission>
      }
    />
    <Route
      path="manage/transaction"
      element={
        <RequirePermission permission={"SHOWTIME_MANAGE"}>
          <TransactionManagementPage />
        </RequirePermission>
      }
    />
    <Route
      path="manage/loyalty"
      element={
        <RequirePermission permission={"LOYALTY_MANAGE"}>
          <LoyaltyManagementPage />
        </RequirePermission>
      }
    />
    <Route
      path="manage/feedback"
      element={
        <RequirePermission permission={"MOVIE_MANAGE"}>
          <FeedbackPage />
        </RequirePermission>
      }
    />
    <Route
      path="manage/feedback/:movieId"
      element={
        <RequirePermission permission={"MOVIE_MANAGE"}>
          <FeedbackDetailPage />
        </RequirePermission>
      }
    />
    <Route
      path="manage/shift"
      element={
        <RequirePermission permission={"EMPLOYEE_MANAGE"}>
          <ShiftManagementPage />
        </RequirePermission>
      }
    />
    <Route
      path="manage/salary"
      element={
        <RequirePermission permission={"EMPLOYEE_MANAGE"}>
          <SalaryManagementPage />
        </RequirePermission>
      }
    />
  </Route>
);
