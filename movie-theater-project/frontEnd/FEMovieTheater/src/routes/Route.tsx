import {
  Navigate,
  useNavigate,
  useSearchParams,
  useLocation,
} from "react-router-dom";
import { useAuthContext } from "../context/AuthContext.tsx";
import React, { useEffect } from "react";
import { apiVerifyEmail } from "../apis/modules/apiAuth.ts";
import { LoadingComponent } from "../components/common/Loading.tsx";
// import {toast} from "react-toastify";
import { saveCurrentPath } from "../utils/modules/redirectUtils.ts";
import { Permission, Role } from "../interfaces/modules/auth.ts";
import { toast } from "react-toastify";

interface ProtectedRouteProps {
  element: React.ReactNode;
}

export const ProtectedRoute: React.FC<ProtectedRouteProps> = ({ element }) => {
  const { user, authLoading, isAuthenticated } = useAuthContext();
  // @ts-ignore
  const location = useLocation();

  if (authLoading) {
    return <LoadingComponent type={"Component"} />;
  }

  if (!isAuthenticated || !user) {
    saveCurrentPath();
    return <Navigate to="/login" replace />;
  }

  return element;
};

interface RequirePermissionProps {
  permission: Permission;
  children: React.ReactNode;
}

export const RequirePermission: React.FC<RequirePermissionProps> = ({
  permission,
  children,
}) => {
  const { user, authLoading } = useAuthContext();

  if (authLoading) return <LoadingComponent type="Component" />;

  if (!user?.permissions.includes(permission)) {
    toast.warn("You haven't permission for this manage");
    return <Navigate to="/403" replace />;
  }

  return <>{children}</>;
};

interface PublicRouteProps {
  element: React.ReactNode;
  // redirectTo?: string;
}

export const PublicRoute: React.FC<PublicRouteProps> = ({ element }) => {
  const { user } = useAuthContext();

  if (user?.roles.includes("ROLE_ADMIN")) {
    return <Navigate to={"/admin/dashboard/revenue-report"} replace />;
  }

  if (user?.roles.includes("ROLE_MANAGER")) {
    return <Navigate to={"/admin/manage/user"} replace />;
  }

  if (user?.roles.includes("ROLE_EMPLOYEE")) {
    return <Navigate to={"/employee"} replace />;
  }

  return element;
};

export const GuestOnlyRoute: React.FC<{ element: React.ReactNode }> = ({
  element,
}) => {
  const { isAuthenticated, authLoading } = useAuthContext();

  if (authLoading) return <LoadingComponent type={"Component"} />;

  if (isAuthenticated) return <Navigate to="/home" replace />;

  return element;
};

export const VerifyEmailRoute = () => {
  const [searchParams] = useSearchParams();
  const token = searchParams.get("token");
  const navigate = useNavigate();

  const handleVerify = async () => {
    if (!token) return; // kiểm tra token có tồn tại không
    const response = await apiVerifyEmail(token);
    if (response) {
      navigate("/login");
    } else {
      navigate("/home");
    }
  };

  useEffect(() => {
    handleVerify().then();
  }, []);

  return (
    <>
      <LoadingComponent type={"Component"} />
    </>
  );
};
