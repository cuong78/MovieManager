# Movie Theater Management System - Setup Guide

## 📋 Tổng quan dự án

Hệ thống quản lý rạp chiếu phim bao gồm:
- **Backend**: Spring Boot 3.5.0 + Java 17
- **Frontend**: React 19 + Vite
- **Database**: PostgreSQL 17.5
- **Cache**: Redis 7
- **Additional**: OAuth2, Payment Integration, AI Chat

## 🚀 Hướng dẫn cài đặt nhanh (Khuyến nghị)

clone project từ gitLab về : http://git.fa.edu.vn/hcm25_cpl_java_04/group5.git 

### Sử dụng Docker (Dễ nhất)

```bash
# 1. Clone project và chuyển vào thư mục
cd movie-theater-project

# 2. 
    # Chạy tất cả services với Docker
    make setup-docker  (đảm bảo máy phải có Make, vào terminal chạy với quyền Administrator : choco install make ) 


     # Hoặc sử dụng docker-compose trực tiếp
    docker-compose up -d
```

**Truy cập ứng dụng:**
- Frontend: http://localhost:5173
- Backend API: http://localhost:8080
- Database: localhost:5432
- Redis: localhost:6379


## 📝 Sử dụng Makefile

Project cung cấp Makefile để dễ dàng quản lý:

```bash
# Xem tất cả commands có sẵn
make help

# Setup với Docker (khuyến nghị)
make setup-docker

##### hoặc 
# Setup thủ công
make setup-manual

# Chạy backend development
make dev-backend

# Chạy frontend development  
make dev-frontend

# Build backend
make build-backend

# Build frontend
make build-frontend

# Chạy tests
make test-backend

# Xem logs
make logs

# Kiểm tra trạng thái services
make status

# Dừng tất cả services
make stop-services

# Xóa containers và volumes
make clean

# Troubleshooting guide
make troubleshoot

# Thông tin project
make info
```

## 🔧 Hướng dẫn cài đặt thủ công (Manual Setup) ( phải viết nhiều lệnh)

### Bước 1: Cài đặt phần mềm cần thiết

#### 1.1 Java 17+
```bash
# Tải và cài đặt từ https://adoptium.net/
# Kiểm tra version
java --version
```

#### 1.2 Node.js 18+ và npm
```bash
# Tải và cài đặt từ https://nodejs.org/
# Kiểm tra version
node --version
npm --version
```

#### 1.3 PostgreSQL 17+
```bash
# Option 1: Cài đặt PostgreSQL thông thường
# Tải từ https://www.postgresql.org/download/

# Option 2: Sử dụng Docker (Khuyến nghị)
docker run -d --name postgres \
  -e POSTGRES_PASSWORD=123456 \
  -e POSTGRES_USER=postgres \
  -p 5432:5432 \
  postgres:17.5
```

#### 1.4 Redis 7+
```bash
# Option 1: Cài đặt Redis cho Windows
# Tải từ https://github.com/microsoftarchive/redis/releases

# Option 2: Sử dụng Docker (Khuyến nghị)
docker run -d --name redis \
  -p 6379:6379 \
  redis:7-alpine
```

### Bước 2: Cấu hình Database

```sql
-- Tạo database (nếu cần)
CREATE DATABASE movie_theater;

-- Application sẽ tự động tạo tables khi chạy lần đầu
```

**Thông tin kết nối database:**
- Host: localhost
- Port: 5432
- Database: postgres
- Username: postgres
- Password: 123456

### Bước 3: Chạy Backend (Spring Boot)

```bash
# Chuyển vào thư mục backend
cd backEnd/MovieTheater

# Build project
./mvnw clean install

# Chạy application
./mvnw spring-boot:run
```

Backend sẽ chạy tại: http://localhost:8080

### Bước 4: Chạy Frontend (React)

```bash
# Chuyển vào thư mục frontend
cd frontEnd/FEMovieTheater

# Cài đặt dependencies
npm install

# Chạy development server
npm run dev
```

Frontend sẽ chạy tại: http://localhost:5173


