# 🎬 Movie Theater Management System

<div align="center">

![Movie Theater](https://img.shields.io/badge/Movie-Theater-red?style=for-the-badge&logo=cinema4d)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.0-brightgreen?style=for-the-badge&logo=spring)
![React](https://img.shields.io/badge/React-19-blue?style=for-the-badge&logo=react)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17.5-blue?style=for-the-badge&logo=postgresql)
![Redis](https://img.shields.io/badge/Redis-7-red?style=for-the-badge&logo=redis)

**Hệ thống quản lý rạp chiếu phim hiện đại với AI Chat Assistant và thanh toán trực tuyến**

## 🌟 [**DEMO TRỰC TIẾP**](https://movie.milize-lena.space/) 🌟

[🚀 Hướng dẫn cài đặt](#-hướng-dẫn-cài-đặt) •
[📖 Tài liệu API](#-tài-liệu-api) •
[🎯 Tính năng](#-tính-năng-chính) •
[🏗️ Kiến trúc](#-kiến-trúc-hệ-thống)

</div>

---

## 📋 Tổng quan dự án

Hệ thống quản lý rạp chiếu phim tích hợp đầy đủ các chức năng từ quản lý phim, đặt vé, thanh toán cho đến báo cáo tài chính và chương trình khách hàng thân thiết. Được xây dựng công nghệ hiện đại.

### 🏢 Dành cho ai?
- **👑 Admin**: Quản lý toàn bộ hệ thống
- **👨‍💼 Employee**: Bán vé, hỗ trợ khách hàng  
- **👤 Member**: Đặt vé online, tích điểm thưởng
- **🌐 Guest**: Xem phim, đặt vé cơ bản

---

## 🎯 Tính năng chính

### 🎬 **Quản lý Phim & Lịch chiếu**
- ✅ CRUD phim với thông tin chi tiết (thể loại, diễn viên, đạo diễn, trailer)
- ✅ Quản lý lịch chiếu theo phòng chiếu và khung giờ
- ✅ Tự động tạo lịch chiếu hàng loạt
- ✅ Phân loại phim: Đang chiếu, Sắp chiếu, Phim hot

### 🎫 **Hệ thống đặt vé thông minh**
- ✅ Đặt vé online với giao diện trực quan
- ✅ Chọn ghế real-time
- ✅ Đặt combo đồ ăn kèm vé
- ✅ QR Code cho vé điện tử
- ✅ Hỗ trợ đặt vé cho Guest và Member

### 💳 **Thanh toán đa dạng**
- ✅ **VNPay** - Thanh toán trực tuyến
- ✅ **Tiền mặt** - Cho nhân viên bán tại quầy
- ✅ **Ví điểm** - Sử dụng điểm tích lũy
- ✅ Áp dụng mã giảm giá và khuyến mãi

### 🏆 **Chương trình khách hàng thân thiết**
- ✅ Hệ thống tích điểm: **10.000 VNĐ = 1 điểm**
- ✅ Phân hạng khách hàng (Bronze, Silver, Gold, Platinum)
- ✅ Giảm giá theo hạng thành viên
- ✅ Quản lý điểm và lịch sử giao dịch

### 🤖 **AI Chat Assistant** 
- ✅ **Google Gemini 2.0 Flash** integration
- ✅ Tư vấn phim, lịch chiếu thông minh
- ✅ Đặt vé thông qua chat
- ✅ Hỗ trợ 24/7 cho khách hàng
- ✅ Context-aware conversation

### 📊 **Báo cáo & Phân tích**
- ✅ Dashboard tổng quan doanh thu
- ✅ Báo cáo tài chính theo tháng/quý/tùy chỉnh
- ✅ Phân tích hiệu suất phim
- ✅ Báo cáo chi phí và lợi nhuận
- ✅ Export PDF/Excel

### 🔐 **Bảo mật & Quyền hạn**
- ✅ JWT Authentication với Refresh Token
- ✅ OAuth2 (Google, Facebook) 
- ✅ Role-based Access Control (RBAC)
- ✅ Permission-based Authorization
- ✅ Rate limiting và CORS

### 🌐 **Tích hợp bên ngoài**
- ✅ **NewsAPI** - Tin tức điện ảnh
- ✅ **Email Service** - Xác thực và thông báo
- ✅ **SMS** - OTP và thông báo
- ✅ **Redis** - Cache và session management

---

## 🏗️ Kiến trúc hệ thống

### 🔧 **Tech Stack**

#### Backend (Spring Boot 3.5.0)
```
🟢 Java 17
🟢 Spring Security 6
🟢 Spring Data JPA
🟢 PostgreSQL 17.5
🟢 Redis 7
🟢 Spring AI (Gemini)
🟢 MapStruct
🟢 Maven
```

#### Frontend (React 19)
```
🔵 TypeScript
🔵 Vite 6.3.5
🔵 Ant Design
🔵 TailwindCSS 4.1.8
🔵 Axios
🔵 React Router 7
```

#### DevOps & Deployment
```
🐳 Docker & Docker Compose
📋 Makefile automation
📊 JaCoCo (Test Coverage)
```

### 📐 **Kiến trúc tổng thể**

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   React Web     │    │  Mobile PWA     │    │   Admin Panel   │
│   (Port 5173)   │    │  (Responsive)   │    │  (Role-based)   │
└─────────┬───────┘    └─────────┬───────┘    └─────────┬───────┘
          │                      │                      │
          └──────────────────────┼──────────────────────┘
                                 │
                ┌─────────────────▼─────────────────┐
                │         API Gateway              │
                │      (Spring Boot 3.5.0)        │
                │        Port: 8080                │
                └─────────────────┬─────────────────┘
                                  │
        ┌─────────────────────────┼─────────────────────────┐
        │                         │                         │
┌───────▼────────┐    ┌──────────▼────────┐    ┌──────────▼────────┐
│ PostgreSQL DB  │    │    Redis Cache    │    │  External APIs   │
│  (Port 5432)   │    │   (Port 6379)     │    │ • VNPay          │
│ • Movies       │    │ • Sessions        │    │ • Google OAuth   │ 
│ • Bookings     │    │ • Cache           │    │ • Facebook       │
│ • Users        │    │ • Rate Limiting   │    │ • Email Service  │
│ • Transactions │    │                   │    │ • Gemini AI      │
└────────────────┘    └───────────────────┘    └───────────────────┘
```

---

## 🚀 Hướng dẫn cài đặt

### ⚡ **Cài đặt nhanh với Docker (Khuyến nghị)**

```bash
# 1. Clone dự án
git clone http://git.fa.edu.vn/hcm25_cpl_java_04/group5.git
cd movie-theater-project

# 2. Chạy tất cả services
make quick-start
# hoặc
docker-compose up -d

# 3. Truy cập ứng dụng
# Frontend: http://localhost:5173
# Backend:  http://localhost:8080
# Database: localhost:5432 (postgres/123456)
```

### 🛠️ **Cài đặt thủ công (Development)**

#### Yêu cầu hệ thống:
- ☕ **Java 17+**
- 🟢 **Node.js 18+** 
- 🐘 **PostgreSQL 17+**
- 🔴 **Redis 7+**
- 🔧 **Maven 3.8+**

#### Backend Setup:
```bash
cd backEnd/MovieTheater

# Cấu hình database
createdb movie_theater

# Build và chạy
./mvnw clean install
./mvnw spring-boot:run
```

#### Frontend Setup:
```bash
cd frontEnd/FEMovieTheater

# Cài dependencies
npm install

# Chạy dev server
npm run dev
```

### 🔧 **Makefile Commands**

```bash
make help              # Xem tất cả lệnh
make quick-start       # Khởi động nhanh
make setup-docker      # Setup với Docker
make dev-backend       # Chạy backend development
make dev-frontend      # Chạy frontend development
make test-backend      # Chạy tests
make clean            # Xóa containers và volumes
```

---

## 📖 Tài liệu API

### 🎬 **Movie Management**
```http
GET    /api/movies/getAll              # Lấy danh sách phim (Admin)
GET    /api/movies/detail/{id}         # Chi tiết phim
GET    /api/movies/upcomingMovies      # Phim đang chiếu
GET    /api/movies/comingSoon          # Phim sắp chiếu
POST   /api/movies                     # Tạo phim mới (Admin)
PUT    /api/movies/{id}                # Cập nhật phim (Admin)
DELETE /api/movies/{id}                # Xóa phim (Admin)
```

### 🎫 **Booking System**
```http
POST   /api/booking/create             # Tạo booking mới
GET    /api/booking/my-bookings        # Lấy booking của user
GET    /api/booking/generate-qr/{id}   # Tạo QR code
POST   /api/booking/scan-qr            # Scan QR code
POST   /api/booking/ai-booking         # Đặt vé qua AI Chat
```

### 💳 **Payment Processing**
```http
POST   /api/payment/create-vnpay-url   # Tạo link thanh toán VNPay
GET    /api/payment/vnpay-return       # Xử lý callback VNPay
POST   /api/payment/cash               # Thanh toán tiền mặt (Employee)
GET    /api/payment/vnpay-ipn          # VNPay IPN handler
```

### 🏆 **Loyalty System**
```http
GET    /api/loyalty/info/{userId}      # Thông tin loyalty của user
GET    /api/loyalty/programs           # Danh sách chương trình
GET    /api/loyalty/tiers/{loyaltyId}  # Các hạng trong chương trình
POST   /api/loyalty/adjust-points      # Điều chỉnh điểm (Admin)
GET    /api/loyalty/point-history      # Lịch sử điểm
```

### 🤖 **AI Chat Assistant**
```http
POST   /api/chat-with-User             # Chat cho user đã đăng nhập
POST   /api/chat-with-guest            # Chat cho guest
```

### 👥 **User Management**
```http
POST   /api/register                   # Đăng ký tài khoản
POST   /api/login                      # Đăng nhập
POST   /api/refresh-token              # Refresh JWT token
POST   /api/forgot-password            # Quên mật khẩu
POST   /api/google-login               # Đăng nhập Google
GET    /api/users                      # Danh sách users (Admin)
```

### 📊 **Analytics & Reports**
```http
GET    /api/dashboard/revenue          # Báo cáo doanh thu
GET    /api/expense-reports            # Báo cáo chi phí
GET    /api/financial-summary/monthly  # Tổng kết tài chính tháng
GET    /api/analytics/movie-performance # Hiệu suất phim
```

---

## 🗂️ Cấu trúc dự án

```
movie-theater-project/
├── 📁 backEnd/MovieTheater/           # Spring Boot Backend
│   ├── 📁 src/main/java/com/group5/movietheater/
│   │   ├── 📁 controller/             # REST Controllers
│   │   ├── 📁 service/                # Business Logic
│   │   ├── 📁 serviceimpl/            # Service Implementations  
│   │   ├── 📁 entity/                 # JPA Entities
│   │   ├── 📁 repository/             # Data Access Layer
│   │   ├── 📁 dto/                    # Data Transfer Objects
│   │   ├── 📁 mapper/                 # MapStruct Mappers
│   │   ├── 📁 config/                 # Configuration
│   │   ├── 📁 security/               # Security Configuration
│   │   └── 📁 exception/              # Exception Handling
│   └── 📁 src/test/                   # Unit & Integration Tests
│
├── 📁 frontEnd/FEMovieTheater/        # React Frontend
│   ├── 📁 src/
│   │   ├── 📁 components/             # React Components
│   │   ├── 📁 pages/                  # Page Components
│   │   ├── 📁 apis/                   # API Services
│   │   ├── 📁 hooks/                  # Custom Hooks
│   │   ├── 📁 context/                # React Context
│   │   ├── 📁 interfaces/             # TypeScript Interfaces
│   │   ├── 📁 utils/                  # Utility Functions
│   │   └── 📁 styles/                 # Styling Files
│   └── 📁 public/                     # Static Assets
│
├── 🐳 docker-compose.yml              # Docker Services
├── 📋 Makefile                        # Automation Scripts
├── 📚 SETUP_GUIDE.md                  # Chi tiết cài đặt
└── 📖 README.md                       # File này
```

---

## 🎨 Giao diện người dùng

### 🏠 **Trang chủ**
- Hero banner với phim hot
- Lịch chiếu theo ngày
- Tin tức điện ảnh
- Chương trình khuyến mãi

### 🎬 **Trang phim**
- Danh sách phim đang/sắp chiếu
- Tìm kiếm và lọc theo thể loại
- Chi tiết phim với trailer
- Đánh giá và bình luận

### 🎫 **Đặt vé**
- Chọn phim và suất chiếu
- Sơ đồ ghế tương tác
- Chọn combo đồ ăn
- Áp dụng mã giảm giá
- Thanh toán đa dạng

### 👤 **Tài khoản cá nhân**
- Lịch sử đặt vé
- Điểm tích lũy và hạng thành viên
- Mã giảm giá khả dụng
- Cài đặt thông tin

### 🛠️ **Admin Dashboard**
- Thống kê tổng quan
- Quản lý phim và lịch chiếu
- Quản lý người dùng
- Báo cáo doanh thu
- Cài đặt hệ thống

---

## 🔒 Bảo mật

### 🛡️ **Authentication & Authorization**
```javascript
// JWT Token với Refresh Token
{
  "accessToken": "eyJhbGciOiJIUzI1NiIs...",
  "refreshToken": "dGhpc2lzYXJlZnJlc2h0b2tlbg...",
  "tokenType": "Bearer",
  "expiresIn": 900  // 15 minutes
}

// Role-based Access Control
ROLE_ADMIN    -> Full system access
ROLE_EMPLOYEE -> Customer service operations  
ROLE_MEMBER   -> Booking and personal data
ROLE_GUEST    -> Limited browse access
```

### 🔐 **Security Features**
- ✅ Password encryption (BCrypt)
- ✅ SQL Injection protection (JPA)
- ✅ XSS prevention
- ✅ CSRF protection
- ✅ Rate limiting (Redis)
- ✅ Input validation
- ✅ Secure headers

---

## 💡 AI Chat Assistant

### 🤖 **Tính năng thông minh**

#### **Cho Guest:**
```
🗣️ "Có phim gì hay đang chiếu không?"
🤖 "Hiện tại rạp đang chiếu những phim hot như:
    • Avengers: Endgame (Hành động, Sci-Fi)
    • The Shawshank Redemption (Drama)
    Bạn muốn xem lịch chiếu của phim nào?"
```

#### **Cho Member:**
```
🗣️ "Đặt vé phim Avengers lúc 7h tối"
🤖 "Tôi tìm thấy suất chiếu Avengers lúc 19:00. 
    Bạn muốn chọn ghế không? 
    [Nút: Chọn ghế ngay]"
```

### 🧠 **Context-Aware Conversation**
- Nhớ lịch sử chat trong session
- Hiểu ngữ cảnh đặt vé
- Gợi ý phim dựa trên sở thích
- Tự động navigate đến trang đặt vé

---

## 🏆 Loyalty Program

### 💎 **Hệ thống hạng thành viên**

| Hạng | Điểm yêu cầu | Giảm giá | Đặc quyền |
|------|--------------|----------|-----------|
| 🥉 **Bronze** | 0 - 99 | 0% | Tích điểm cơ bản |
| 🥈 **Silver** | 100 - 499 | 5% | Ưu tiên booking |
| 🥇 **Gold** | 500 - 999 | 10% | Mã giảm giá độc quyền |
| 💎 **Platinum** | 1000+ | 15% | Dịch vụ VIP |

### 💰 **Cách tính điểm**
```
🎫 Mua vé: 10.000 VNĐ = 1 điểm 
🎁 Khuyến mãi: Điểm thưởng đặc biệt
💸 Sử dụng điểm: 1 điểm = 1.000 VNĐ
```

---

## 💳 Thanh toán

### 🏦 **VNPay Integration**
```javascript
// Tạo URL thanh toán
POST /api/payment/create-vnpay-url
{
  "vnpayUrl": "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html?...",
  "expiryTime": "2024-01-15T10:30:00",
  "remainingMinutes": 15
}

// Xử lý callback
GET /api/payment/vnpay-return?vnp_ResponseCode=00&vnp_TxnRef=...
```

### 💵 **Payment Methods**
- **VNPay**: ATM, Visa, MasterCard, QR Pay
- **Cash**: Thanh toán tại quầy (Employee)
- **Points**: Sử dụng điểm tích lũy
- **Mixed**: Kết hợp nhiều phương thức

---

## 📊 Analytics & Reports

### 📈 **Dashboard Metrics**
```
📊 Doanh thu hôm nay: 15.250.000 VNĐ (+12%)
🎫 Vé đã bán: 245 vé
🎬 Phim bán chạy: Avengers (85 vé)
👥 Khách hàng mới: 23 người
```

### 📋 **Report Types**
- **Revenue Report**: Doanh thu theo thời gian
- **Movie Performance**: Hiệu suất từng phim
- **Customer Analytics**: Phân tích khách hàng
- **Financial Summary**: Tổng kết tài chính
- **Expense Report**: Báo cáo chi phí

---



## 🧪 Testing

### 📊 **Test Coverage**
```bash
# Chạy tests với coverage
./mvnw clean test jacoco:report

# Xem report tại:
target/site/jacoco/index.html

# Current Coverage: ~85%
```

### 🔍 **Test Categories**
- **Unit Tests**: Service logic, Mappers
- **Integration Tests**: API endpoints, Database
- **Security Tests**: Authentication, Authorization
- **Performance Tests**: Load testing, Stress testing

---

## 🚀 Deployment

### 🐳 **Docker Production**
```bash
# Build production images
docker-compose -f docker-compose.prod.yml build

# Deploy to production
docker-compose -f docker-compose.prod.yml up -d

# Health check
curl http://localhost:8080/actuator/health
```

### 🌐 **Production URLs**
- **Live Demo**: https://movie.milize-lena.space/
- **Frontend**: https://movietheater.yourdomain.com
- **Backend API**: https://api.movietheater.yourdomain.com
- **Admin Panel**: https://admin.movietheater.yourdomain.com

---

## 🛠️ Troubleshooting

### ❗ **Common Issues**

#### 🐘 Database Connection Error
```bash
# Kiểm tra PostgreSQL service
sudo service postgresql status

# Tạo database nếu chưa có
createdb movie_theater

# Kiểm tra kết nối
psql -h localhost -U postgres -d movie_theater
```

#### 🔴 Redis Connection Error  
```bash
# Khởi động Redis
redis-server

# Kiểm tra Redis
redis-cli ping
# Expected: PONG
```

#### ⚙️ Build Errors
```bash
# Clean và rebuild
./mvnw clean install -DskipTests
npm install --force

# Xóa cache
rm -rf node_modules package-lock.json
npm install
```

### 📞 **Getting Help**
```bash
make troubleshoot    # Xem hướng dẫn chi tiết
make help           # Danh sách commands
make info           # Thông tin project
```

---

## 👥 Team & Contributors

### 🏆 **Development Team**
- **Project Manager**: Quản lý dự án và coordination
- **Backend Developer**: Spring Boot, PostgreSQL, Redis
- **Frontend Developer**: React, TypeScript, UI/UX
- **DevOps Engineer**: Docker, CI/CD, Deployment
- **QA Engineer**: Testing, Quality Assurance

### 📧 **Contact**
- **Repository**: http://git.fa.edu.vn/hcm25_cpl_java_04/group5
- **Issues**: Báo lỗi và đề xuất tính năng
- **Documentation**: Tài liệu chi tiết và API docs

---

## 📝 License

```
MIT License

Copyright (c) 2025 Group 5 - Movie Theater Management System

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.
```




<div align="center">

### 🎬 **Thank you for using Movie Theater Management System!** 🎬

[![Made with ❤️](https://img.shields.io/badge/Made%20with-❤️-red.svg)](https://github.com/your-repo)
[![Powered by Spring Boot](https://img.shields.io/badge/Powered%20by-Spring%20Boot-green.svg)](https://spring.io/projects/spring-boot)
[![Built with React](https://img.shields.io/badge/Built%20with-React-blue.svg)](https://reactjs.org/)

**⭐ Star this repository if you find it helpful!**

</div>
