# Hệ thống Redirect sau khi đăng nhập

## Tổng quan

Hệ thống này giải quyết vấn đề mất endpoint ban đầu khi reload trang hoặc khi token hết hạn. Khi người dùng truy cập vào một trang protected mà chưa đăng nhập hoặc token đã hết hạn, hệ thống sẽ:

1. **Lưu trữ endpoint hiện tại** trước khi chuyển hướng về trang login
2. **Khôi phục endpoint** sau khi đăng nhập thành công
3. **Xử lý các trường hợp đặc biệt** như role-based redirect

## Cách hoạt động

### 1. Lưu trữ endpoint

Khi người dùng truy cập vào một trang protected mà chưa đăng nhập:

```typescript
// Trong ProtectedRoute
if (!isAuthenticated) {
  saveCurrentPath(); // Lưu trữ endpoint hiện tại
  return <Navigate to="/login" replace/>
}
```

### 2. Khôi phục endpoint

Sau khi đăng nhập thành công, người dùng được chuyển hướng đến `/redirect`:

```typescript
// Trong useAuth.ts
const checkLoginValid = (response: LoginResponse | null) => {
  if (response?.token && response?.refreshToken) {
    if (handleDecodeToken(response.token, response.refreshToken)) {
      navigate('/redirect'); // Chuyển hướng đến RedirectPage
    }
  }
}
```

### 3. Xử lý redirect

`RedirectPage` sẽ kiểm tra và khôi phục endpoint đã lưu trữ:

```typescript
// Trong RedirectPage
useEffect(() => {
  const redirectPath = getRedirectPath();
  
  if (redirectPath) {
    clearRedirectPath();
    navigate(redirectPath); // Khôi phục endpoint ban đầu
    return;
  }

  // Nếu không có endpoint đã lưu trữ, chuyển hướng theo role
  if (user?.roles.includes('ROLE_ADMIN')) {
    navigate('/admin/dashboard/overview');
  } else if (user?.roles.includes('ROLE_EMPLOYEE')) {
    navigate('/employee');
  } else {
    navigate('/home');
  }
}, [user, navigate]);
```

## Các utility functions

### `saveCurrentPath()`
Lưu trữ endpoint hiện tại từ `window.location`

### `getRedirectPath()`
Lấy endpoint đã lưu trữ từ localStorage

### `clearRedirectPath()`
Xóa endpoint đã lưu trữ khỏi localStorage

### `hasRedirectPath()`
Kiểm tra xem có endpoint đã lưu trữ không

## Luồng xử lý

1. **Người dùng truy cập trang protected** (ví dụ: `/booking/select-seat/123/456`)
2. **Kiểm tra xác thực** - nếu chưa đăng nhập hoặc token hết hạn
3. **Lưu trữ endpoint** - `/booking/select-seat/123/456` được lưu vào localStorage
4. **Chuyển hướng về login** - người dùng được chuyển đến `/login`
5. **Đăng nhập thành công** - người dùng được chuyển đến `/redirect`
6. **Khôi phục endpoint** - RedirectPage kiểm tra và chuyển hướng về `/booking/select-seat/123/456`

## Xử lý các trường hợp đặc biệt

### Token hết hạn
- Khi token hết hạn, hệ thống sẽ thử refresh token
- Nếu refresh thành công, người dùng vẫn ở trang hiện tại
- Nếu refresh thất bại, người dùng được chuyển về login và endpoint được lưu trữ

### Role-based redirect
- Nếu không có endpoint đã lưu trữ, hệ thống sẽ chuyển hướng theo role:
  - `ROLE_ADMIN` → `/admin/dashboard/overview`
  - `ROLE_EMPLOYEE` → `/employee`
  - `MEMBER` → `/home`

### Logout
- Khi logout, endpoint đã lưu trữ sẽ được xóa để tránh conflict

## Lợi ích

1. **Trải nghiệm người dùng tốt hơn** - không bị mất context khi reload
2. **Bảo mật** - vẫn đảm bảo xác thực đầy đủ
3. **Linh hoạt** - hỗ trợ cả manual login và OAuth (Google, Facebook)
4. **Dễ bảo trì** - code được tổ chức rõ ràng với utility functions 