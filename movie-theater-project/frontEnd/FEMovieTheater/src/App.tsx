import "./App.scss";
import React, { Suspense, lazy } from "react";
import { HashRouter, Route, Routes } from "react-router-dom";
import { AuthProvider } from "./context/AuthContext.tsx";
import { ChatProvider } from "./context/ChatContext.tsx";
import { VerifyEmailRoute } from "./routes/Route.tsx";
import { AppToastContainer } from "./config/toastConfig.tsx";
import { LoadingComponent } from "./components/common/Loading.tsx";
import { PublicEndpoint } from "./routes/Public.tsx";
import { GuestOnlyEndpoint } from "./routes/GuestOnly.tsx";
import { MemberEndpoint } from "./routes/Member.tsx";
import { EmployeeEndpoint } from "./routes/Employee.tsx";
import { ManageRoutes } from "./routes/ManageRoute.tsx";
import ScrollToTop from "./components/common/ScrollToTop.tsx";
import ChatWidget from "./components/common/ChatWidget.tsx";

// Lazy-loaded Pages
const VnpayReturnPage = lazy(
  () =>
    import(
      /* webpackChunkName: "vnpay-return-page", webpackPrefetch: true */
      "./pages/BookingPage/VnPayReturnPage.tsx"
    )
);

const RedirectPage = lazy(
  () =>
    import(
      /* webpackChunkName: "redirect-page", webpackPrefetch: true */
      "./pages/PublicPage/RedirectPage.tsx"
    )
);

export const App: React.FC = () => {
  return (
    <AuthProvider>
      <ChatProvider>
        <AppToastContainer />
        <HashRouter>
          <Suspense fallback={<LoadingComponent type={"Component"} />}>
            <ScrollToTop />

            <Routes>
              {/* Member Routes */}
              {MemberEndpoint}

              {/* Employee Routes */}
              {EmployeeEndpoint}

              {/* Admin Routes */}
              {ManageRoutes}

              {/* Auth Routes */}
              {GuestOnlyEndpoint}
              <Route path="/verify-email" element={<VerifyEmailRoute />} />

              {/* Redirect Route for handling post-login navigation */}
              <Route path="/redirect" element={<RedirectPage />} />

              {/* Public Routes */}
              {PublicEndpoint}

              {/* Payment Route */}
              <Route path="/payment/vnpay-return" element={<VnpayReturnPage />} />

              {/* Not Found */}
            </Routes>
            <ChatWidget />
          </Suspense>
        </HashRouter>
      </ChatProvider>
    </AuthProvider>
  );
};
