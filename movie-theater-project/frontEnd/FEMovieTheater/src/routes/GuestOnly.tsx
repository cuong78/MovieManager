import {Outlet, Route} from "react-router-dom";
import {GuestOnlyRoute} from "./Route.tsx";
import {lazy} from "react";
const LoginPage = lazy(() => import(
    /* webpackChunkName: "login-page", webpackPrefetch: true */
    "../pages/PublicPage/LoginPage.tsx"
    ));
const RegisterPage = lazy(() => import(
    /* webpackChunkName: "register-page", webpackPrefetch: true */
    "../pages/PublicPage/RegisterPage.tsx"
    ));
// const ForgotPasswordPage = lazy(() => import(
//     /* webpackChunkName: "forgot-password", webpackPrefetch: true */
//     "../pages/PublicPage/ForgotPasswordPage.tsx"
//     ));
const ResetPasswordPage = lazy(() => import(
    /* webpackChunkName: "reset-password", webpackPrefetch: true */
    "../pages/PublicPage/ResetPasswordPage.tsx"
    ));

export const GuestOnlyEndpoint = (
    <Route element={<GuestOnlyRoute element={<Outlet />} />}>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />}/>
        {/*<Route path="/forgot-password" element={<ForgotPasswordPage />}/>*/}
        <Route path="/reset-password" element={<ResetPasswordPage />}/>
    </Route>
)