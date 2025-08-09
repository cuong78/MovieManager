# Docker Configuration Guide

## Profiles và Environment Configuration

Dự án này có 2 cách chạy khác nhau:

### 1. Local Development (make quick-start)
- Sử dụng `SPRING_PROFILES_ACTIVE=default`
- Chạy với `application.properties`
- Thích hợp cho development và testing

### 2. Production Build (DockerHub)
- Sử dụng `SPRING_PROFILES_ACTIVE=prod`
- Chạy với `application-prod.properties`
- Thích hợp cho production deployment

## Cách sử dụng

### Cho Local Development:
```bash
# Khách hàng pull code về và chạy
make quick-start
```
- Backend sẽ chạy với `application.properties`
- Database: localhost PostgreSQL
- Redis: localhost Redis

### Cho Production Build (Push lên DockerHub):
```bash
# Build image cho production
make build-backend-prod

# Hoặc build trực tiếp
cd backEnd/MovieTheater
docker build -f Dockerfile.prod -t your-dockerhub/movie-theater-backend:latest .
docker push your-dockerhub/movie-theater-backend:latest
```
- Backend sẽ chạy với `application-prod.properties`
- Cần environment variables cho production

## Files Structure:
- `Dockerfile` - Cho local development (không set profile cố định)
- `Dockerfile.prod` - Cho production build (set `SPRING_PROFILES_ACTIVE=prod`)
- `docker-compose.yml` - Override profile thành `default` cho local development

## Environment Variables cần thiết cho Production:
```bash
DBMS_CONNECTION=jdbc:postgresql://your-db-host:5432/movie_theater
DBMS_USERNAME=your-db-user
DBMS_PASSWORD=your-db-password
JWT_SECRET=your-jwt-secret
USERNAME_MAIL=your-email
PASSWORD_MAIL=your-email-password
GOOGLE_ID=your-google-oauth-id
GOOGLE_SECRET=your-google-oauth-secret
FACEBOOK_ID=your-facebook-oauth-id
FACEBOOK_SECRET=your-facebook-oauth-secret
NEWAPI_KEY=your-news-api-key
GEMINI_KEY=your-gemini-api-key
FRONTEND_URL=https://your-frontend-url/
HOST_REDIS=your-redis-host
PORT_REDIS=6379
```
