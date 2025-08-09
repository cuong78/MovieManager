import React, {
  createContext,
  useContext,
  useState,
  useEffect,
  ReactNode,
} from "react";
import { AuthContextType, DecodedToken } from "../interfaces/modules/auth.ts";
import { apiLogout, apiRefreshToken } from "../apis/modules/apiAuth.ts";
import { decodeToken } from "../utils/modules/decodeToken.ts";
// import LoadingRedirectPage from "../pages/AuthPage/LoadingPage.tsx";
import { toast } from "react-toastify";
import dayjs from "dayjs";
import { clearRedirectPath } from "../utils/modules/redirectUtils.ts";

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const AuthProvider: React.FC<{ children: ReactNode }> = ({
  children,
}) => {
  const [user, setUser] = useState<DecodedToken | null>(null);
  const [isAuthenticated, setIsAuthenticated] = useState<boolean>(false);
  const [authLoading, setAuthLoading] = useState<boolean>(true);

  useEffect(() => {
    const initializeAuth = async () => {
      setAuthLoading(true);
      const token = localStorage.getItem("token");
      if (token) {
        try {
          const decodedToken = decodeToken(token);
          if (decodedToken) {
            // Kiểm tra token có hết hạn chưa
            const now = dayjs();
            const expTime = dayjs.unix(decodedToken.exp);
            const diff = expTime.diff(now, "second");

            if (diff > 0) {
              // Token còn hợp lệ
              setUser(decodedToken);
              setIsAuthenticated(true);
            } else {
              // Token hết hạn, thử refresh
              await handleRefreshToken();
            }
          } else {
            // Token không hợp lệ, xóa khỏi localStorage
            localStorage.removeItem("token");
            localStorage.removeItem("refreshToken");
          }
        } catch (error) {
          console.error("Token validation error:", error);
          localStorage.removeItem("token");
          localStorage.removeItem("refreshToken");
        }
      }
      setAuthLoading(false);
    };

    initializeAuth();
  }, []);

  const handleDecodeToken = (token: string, refreshToken: string) => {
    try {
      const decodedToken = decodeToken(token);
      if (decodedToken) {
        setUser(decodedToken);
        setIsAuthenticated(true);
        localStorage.setItem("token", token);
        localStorage.setItem("refreshToken", refreshToken);
        return true;
      }
      return false;
    } catch (error) {
      console.error("Token decode error:", error);
      return false;
    }
  };

  const checkTokenExpiration = async () => {
    const token = localStorage.getItem("token");
    if (!token) return;

    try {
      const decodedToken = decodeToken(token);
      if (!decodedToken) {
        await handleLogout();
        return;
      }

      const now = dayjs();
      const expTime = dayjs.unix(decodedToken.exp);
      const diff = expTime.diff(now, "second");

      if (diff <= 0) {
        // Token hết hạn, thử refresh
        await handleRefreshToken();
        return;
      }

      if (diff <= 60) {
        // Token sắp hết hạn, refresh trước
        await handleRefreshToken();
      }
    } catch (error) {
      console.error("Token validation error:", error);
      await handleLogout();
    }
  };

  const handleRefreshToken = async () => {
    try {
      const refreshToken = localStorage.getItem("refreshToken");
      if (!refreshToken) {
        await handleLogout();
        return;
      }
      const response = await apiRefreshToken(refreshToken);
      if (response?.token) {
        const decodedToken = decodeToken(response.token);
        if (decodedToken) {
          setUser(decodedToken);
          setIsAuthenticated(true);
          localStorage.setItem("token", response.token);
          localStorage.setItem("refreshToken", response.refreshToken);
          toast.success("Phiên làm việc đã được gia hạn");
        } else {
          await handleLogout();
        }
      } else {
        await handleLogout();
      }
    } catch (error) {
      console.error("Refresh token error:", error);
      toast.error("Phiên làm việc đã hết hạn, vui lòng đăng nhập lại");
      await handleLogout();
    }
  };

  const handleLogout = async () => {
    try {
      await apiLogout();
    } catch (error) {
      console.error("Logout error:", error);
    } finally {
      setUser(null);
      setIsAuthenticated(false);
      localStorage.removeItem("token");
      localStorage.removeItem("refreshToken");
      clearRedirectPath();
    }
  };

  useEffect(() => {
    const token = localStorage.getItem("token");
    if (!token) {
      return;
    }

    checkTokenExpiration();

    const interval = setInterval(() => {
      checkTokenExpiration();
    }, 30000); // Kiểm tra mỗi 30 giây

    return () => clearInterval(interval);
  }, []);

  const contextValue: AuthContextType = {
    user,
    isAuthenticated,
    handleDecodeToken,
    handleLogout,
    authLoading,
  };

  return (
    <AuthContext.Provider value={contextValue}>{children}</AuthContext.Provider>
  );
};

export const useAuthContext = (): AuthContextType => {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error("useAuth must be used within an AuthProvider");
  }
  return context;
};
