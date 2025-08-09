import React, { useState, useEffect } from "react";
import { useNavigate, useLocation } from "react-router-dom";
import { Layout, Menu, Breadcrumb, theme, Button } from "antd";
import type { MenuProps } from "antd";
import {
  DashboardOutlined,
  UserOutlined,
  TeamOutlined,
  VideoCameraOutlined,
  GiftOutlined,
  ShopOutlined,
  ClockCircleOutlined,
  DollarOutlined,
} from "@ant-design/icons";
import { MdManageHistory } from "react-icons/md";
import { useAuthContext } from "../../context/AuthContext.tsx";
import { FaUserCog } from "react-icons/fa";
import { FaUserEdit } from "react-icons/fa";
import { RiCoupon2Line } from "react-icons/ri";
import { IoFastFoodOutline } from "react-icons/io5";
import { AiOutlineTransaction } from "react-icons/ai";
import { Permission } from "../../interfaces/modules/auth.ts";

const { Header, Content, Sider } = Layout;

type CustomMenuItem = Required<MenuProps>["items"][number] & {
  path?: string;
  children?: CustomMenuItem[];
  permission?: Permission;
};

const AdminLayout: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const { handleLogout } = useAuthContext();
  const [collapsed, setCollapsed] = useState(false);
  const [openKeys, setOpenKeys] = useState<string[]>([]);
  const [selectedKeys, setSelectedKeys] = useState<string[]>([]);
  const navigate = useNavigate();
  const location = useLocation();
  const { pathname } = location;
  const { user } = useAuthContext();

  const {
    token: { colorBgContainer, borderRadiusLG },
  } = theme.useToken();

  const pathSnippets = pathname.split("/").filter((i) => i);
  const breadcrumbItems = pathSnippets.map((snippet) => {
    return { title: snippet.charAt(0).toUpperCase() + snippet.slice(1) };
  });

  const createMenuItems = (items: CustomMenuItem[]): CustomMenuItem[] => {
    return items.map((item) => {
      const newItem = { ...item };
      if (newItem.children) {
        newItem.children = createMenuItems(newItem.children);
      }
      return newItem;
    });
  };

  const topMenuItems: CustomMenuItem[] = createMenuItems([
    {
      key: "dashboard",
      label: "Dashboard",
      icon: <DashboardOutlined />,
      onClick: () => navigate("/admin/dashboard/revenue-report"),
      permission: "REPORT_VIEW",
    },
    {
      key: "manage",
      label: "Management",
      icon: <MdManageHistory />,
      onClick: () => navigate("/admin/manage/role"),
    },
    {
      key: "profile",
      label: "Profile",
      icon: <DashboardOutlined />,
      onClick: () => navigate("/admin/profile"),
    },
  ]);

  const profileSidebarItems: CustomMenuItem[] = createMenuItems([
    {
      key: "my-profile",
      label: "My Profile",
      icon: <UserOutlined />,
      path: "/admin/profile",
      onClick: () => navigate("/admin/profile"),
    },
  ]);

  const dashboardSidebarItems: CustomMenuItem[] = createMenuItems([
    {
      key: "revenue-report",
      label: "Revenue Report",
      icon: <DashboardOutlined />,
      path: "/admin/dashboard/revenue-report",
      permission: "REPORT_VIEW",
      onClick: () => navigate("/admin/dashboard/revenue-report"),
    },
    {
      key: "analytics-sale-trends",
      label: "Analytics Sale Trends",
      icon: <DashboardOutlined />,
      path: "/admin/dashboard/analytics-sale-trends",
      permission: "REPORT_VIEW",
      onClick: () => navigate("/admin/dashboard/analytics-sale-trends"),
    },
    {
      key: "loyalty",
      label: "Loyalty Report",
      icon: <DashboardOutlined />,
      path: "/admin/dashboard/loyalty",
      permission: "REPORT_VIEW",
      onClick: () => navigate("/admin/dashboard/loyalty"),
    },
    {
      key: "analyze-product-performance",
      label: "Analyze Product Performance",
      icon: <DashboardOutlined />,
      path: "/admin/dashboard/analyze-product-performance",
      permission: "REPORT_VIEW",
      onClick: () => navigate("/admin/dashboard/analyze-product-performance"),
    },
    {
      key: "expense-report",
      label: "Expense Report",
      icon: <DashboardOutlined />,
      path: "/admin/dashboard/expense-report",
      permission: "REPORT_VIEW",
      onClick: () => navigate("/admin/dashboard/expense-report"),
    },
    {
      key: "financial-report",
      label: "Financial Report ",
      icon: <DashboardOutlined />,
      path: "/admin/dashboard/financial-report",
      permission: "REPORT_VIEW",
      onClick: () => navigate("/admin/dashboard/financial-report"),
    },
    {
      key: "promotion-report",
      label: "Promotion Report",
      icon: <DashboardOutlined />,
      path: "/admin/dashboard/promotion-report",
      permission: "REPORT_VIEW",
      onClick: () => navigate("/admin/dashboard/promotion-report"),
    },
  ]);

  const managementSidebarItems: CustomMenuItem[] = createMenuItems([
    {
      key: "role",
      icon: <FaUserEdit />,
      label: "Role",
      path: "/admin/manage/role",
      permission: "ROLE_MANAGE",
      onClick: () => navigate("/admin/manage/role"),
    },
    {
      key: "permission",
      label: "Permission",
      icon: <FaUserCog />,
      path: "/admin/manage/permission",
      permission: "PERMISSION_MANAGE",
      onClick: () => navigate("/admin/manage/permission"),
    },
    {
      key: "user",
      label: "User",
      icon: <UserOutlined />,
      path: "/admin/manage/user",
      permission: "USER_MANAGE",
      onClick: () => navigate("/admin/manage/user"),
    },
    {
      key: "employee",
      label: "Employee",
      icon: <TeamOutlined />,
      path: "/admin/manage/employee",
      permission: "EMPLOYEE_MANAGE",
      onClick: () => navigate("/admin/manage/employee"),
    },
    {
      key: "shift",
      label: "Quản lý ca làm",
      icon: <TeamOutlined />,
      path: "/admin/manage/shift",
      permission: "EMPLOYEE_MANAGE",
      onClick: () => navigate("/admin/manage/shift"),
    },
    {
      key: "salary",
      label: "Quản lý lương",
      icon: <DollarOutlined />,
      path: "/admin/manage/salary",
      permission: "EMPLOYEE_MANAGE",
      onClick: () => navigate("/admin/manage/salary"),
    },
    {
      key: "movie",
      label: "Movie",
      icon: <VideoCameraOutlined />,
      path: "/admin/manage/movie",
      permission: "MOVIE_MANAGE",
      onClick: () => navigate("/admin/manage/movie"),
    },
    {
      key: "promotion",
      label: "Promotion",
      icon: <GiftOutlined />,
      path: "/admin/manage/promotion",
      permission: "PROMOTION_MANAGE",
      onClick: () => navigate("/admin/manage/promotion"),
    },
    {
      key: "loyalty",
      label: "Loyalty",
      icon: <GiftOutlined />,
      path: "/admin/manage/loyalty",
      permission: "LOYALTY_MANAGE",
      onClick: () => navigate("/admin/manage/loyalty"),
    },
    {
      key: "coupon",
      label: "Coupon",
      icon: <RiCoupon2Line />,
      path: "/admin/manage/coupon",
      permission: "COUPON_MANAGE",
      onClick: () => navigate("/admin/manage/coupon"),
    },
    {
      key: "cinema-room",
      label: "Cinema Room",
      icon: <ShopOutlined />,
      path: "/admin/manage/cinema-room",
      permission: "CINEMAROOM_MANAGE",
      onClick: () => navigate("/admin/manage/cinema-room"),
    },
    {
      key: "showtime",
      label: "Showtime",
      icon: <ClockCircleOutlined />,
      path: "/admin/manage/showtime",
      permission: "SHOWTIME_MANAGE",
      onClick: () => navigate("/admin/manage/showtime"),
    },
    {
      key: "food",
      label: "Food & Combo",
      icon: <IoFastFoodOutline />,
      path: "/admin/manage/food",
      permission: "FOOD_MANAGE",
      onClick: () => navigate("/admin/manage/food"),
    },
    {
      key: "transaction",
      label: "Transaction",
      icon: <AiOutlineTransaction />,
      path: "/admin/manage/transaction",
      permission: "REPORT_VIEW",
      onClick: () => navigate("/admin/manage/transaction"),
    },
    {
      key: "feedback",
      label: "Quản lý feedback phim",
      icon: <GiftOutlined />,
      path: "/admin/manage/feedback",
      permission: "MOVIE_MANAGE",
      onClick: () => navigate("/admin/manage/feedback"),
    },
  ]);

  const filterMenuByPermission = (
    items: CustomMenuItem[],
    userPermissions: Permission[] = []
  ): CustomMenuItem[] => {
    return items.reduce<CustomMenuItem[]>((acc, item) => {
      if (item.permission && !userPermissions.includes(item.permission)) {
        return acc;
      }
      const newItem: any = { ...item };
      if (item.children) {
        const filteredChildren = filterMenuByPermission(
          item.children,
          userPermissions
        );
        if (filteredChildren.length > 0) {
          newItem.children = filteredChildren;
        } else {
          delete newItem.children;
        }
      }

      acc.push(newItem as CustomMenuItem);
      return acc;
    }, []);
  };

  const getSidebarMenu = (): CustomMenuItem[] => {
    const perms = user?.permissions ?? [];
    if (pathname.startsWith("/admin/manage")) {
      return filterMenuByPermission(managementSidebarItems, perms);
    }
    if (pathname.startsWith("/admin/dashboard")) {
      return filterMenuByPermission(dashboardSidebarItems, perms);
    }
    if (pathname.startsWith("/admin/profile")) {
      return profileSidebarItems;
    }
    return [];
  };

  const findSelectedKeys = (
    items?: CustomMenuItem[],
    currentPath?: string
  ): string[] => {
    if (!items) return [];
    for (const item of items) {
      if (item && item.path === currentPath) {
        return [item.key as string];
      }

      if (item && item.children) {
        const childKeys = findSelectedKeys(item.children, currentPath);
        if (childKeys.length > 0) {
          return childKeys;
        }
      }
    }
    return [];
  };

  const findOpenKeys = (
    items?: CustomMenuItem[],
    currentPath?: string
  ): string[] => {
    const keys: string[] = [];
    if (!items) return [];
    for (const item of items) {
      if (item && item.children) {
        for (const child of item.children) {
          if (child && child.path === currentPath) {
            keys.push(item.key as string);
          }
        }

        const childKeys = findOpenKeys(item.children, currentPath);
        if (childKeys.length > 0) {
          keys.push(item.key as string, ...childKeys);
        }
      }
    }
    return Array.from(new Set(keys));
  };

  const filterTopMenuByReport = (
    items: CustomMenuItem[],
    canViewReport: boolean
  ): CustomMenuItem[] => {
    return items.filter(
      (item) =>
        !item.permission || item.permission !== "REPORT_VIEW" || canViewReport
    );
  };

  // và:
  const getTopMenuItems = () => {
    const canView = user?.permissions.includes("REPORT_VIEW") || false;
    return filterTopMenuByReport(topMenuItems, canView);
  };

  useEffect(() => {
    const sidebarMenu = getSidebarMenu();
    const currentPath = pathname;

    const newSelectedKeys = findSelectedKeys(sidebarMenu, currentPath);
    const newOpenKeys = findOpenKeys(sidebarMenu, currentPath);

    setSelectedKeys(newSelectedKeys);
    setOpenKeys((prev) => Array.from(new Set([...prev, ...newOpenKeys])));
  }, [pathname]);

  return (
    <Layout style={{ minHeight: "100vh" }}>
      <Header
        style={{
          display: "flex",
          alignItems: "center",
          justifyContent: "space-between",
          padding: "0 24px",
        }}
      >
        <div style={{ display: "flex", alignItems: "center", width: "100%" }}>
          <div className="demo-logo" />
          <img
            src="https://res.cloudinary.com/dchh42alp/image/upload/v1748568319/hr7f3jarx9doa3yqakuc.png"
            alt="Logo"
            style={{
              width: 130,
              height: "auto",
              marginRight: 24,
            }}
          />
          <Menu
            theme="dark"
            mode="horizontal"
            selectedKeys={[pathSnippets[1]]}
            items={getTopMenuItems()}
            style={{ flex: 1 }}
          />
        </div>

        <div>
          <Button
            type="primary"
            onClick={() => {
              handleLogout();
              setTimeout(() => {
                navigate("/login");
              }, 500);
            }}
          >
            Logout
          </Button>
        </div>
      </Header>

      <div style={{ padding: "0 48px" }}>
        <Breadcrumb style={{ margin: "16px 0" }} items={breadcrumbItems} />

        <Layout
          style={{
            padding: "24px 0",
            background: colorBgContainer,
            borderRadius: borderRadiusLG,
          }}
        >
          <Sider
            collapsible
            collapsed={collapsed}
            onCollapse={setCollapsed}
            width={250}
            style={{ background: colorBgContainer }}
          >
            <Menu
              mode="inline"
              selectedKeys={selectedKeys}
              openKeys={openKeys}
              onOpenChange={setOpenKeys}
              style={{ height: "100%" }}
              items={getSidebarMenu()}
            />
          </Sider>

          <Content style={{ padding: "0 24px", minHeight: 280 }}>
            <>{children}</>
          </Content>
        </Layout>
      </div>
    </Layout>
  );
};

export default AdminLayout;
