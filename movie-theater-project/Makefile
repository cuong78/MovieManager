

.PHONY: help setup-docker setup-manual install-prereq start-services stop-services clean quick-start quick-stop docker-up docker-down

# Default target
help:
	@echo "Movie Theater Project - Local Setup Guide"
	@echo "=========================================="
	@echo ""
	@echo "Available targets:"
	@echo "  help              - Show this help message"
	@echo "  quick-start       - Quick start with Docker (NO CONFIRMATION)"
	@echo "  setup-docker      - Setup and run using Docker (with info)"
	@echo "  setup-manual      - Setup and run manually (Advanced users)"
	@echo "  start-services    - Start all services"
	@echo "  stop-services     - Stop all services"
	@echo "  clean             - Clean up containers and volumes"
	@echo "  docker-up         - Start Docker services directly"
	@echo "  docker-down       - Stop Docker services directly"
	@echo "  build-backend-prod - Build backend for production (DockerHub)"
	@echo ""
	@echo "Quick Start (Recommended):"
	@echo "  make quick-start"
	@echo ""
	@echo "Alternative commands:"
	@echo "  docker-compose up -d    (start services)"
	@echo "  docker-compose down     (stop services)"
	@echo ""

# =============================================================================
# QUICK COMMANDS (No confirmation needed)
# =============================================================================

quick-start:
	@echo "🚀 Quick starting Movie Theater Project..."
	@echo "Starting PostgreSQL, Redis, Spring Boot Backend, and React Frontend"
	@echo ""
	docker-compose up -d
	@echo ""
	@echo "✅ Setup complete!"
	@echo "🌐 Frontend: http://localhost:5173"
	@echo "🔧 Backend API: http://localhost:8080"
	@echo "📊 Database: PostgreSQL on localhost:5432"
	@echo "⚡ Cache: Redis on localhost:6379"
	@echo ""
	@echo "To stop: make quick-stop"

quick-stop:
	@echo "🛑 Stopping all services..."
	docker-compose down
	@echo "✅ All services stopped!"

docker-up:
	docker-compose up -d

docker-down:
	docker-compose down

# =============================================================================
# OPTION 1: DOCKER SETUP (RECOMMENDED - Easy and Quick)
# =============================================================================

setup-docker:
	@echo "🚀 Setting up Movie Theater Project with Docker..."
	@echo "This will start PostgreSQL, Redis, Spring Boot Backend, and React Frontend"
	@echo ""
	@echo "Prerequisites:"
	@echo "- Docker Desktop must be installed and running"
	@echo "- Ports 5432, 6379, 8080, 5173 must be available"
	@echo ""
	@echo "Starting services with Docker Compose..."
	docker-compose up -d
	@echo ""
	@echo "✅ Setup complete!"
	@echo "🌐 Frontend: http://localhost:5173"
	@echo "🔧 Backend API: http://localhost:8080"
	@echo "📊 Database: PostgreSQL on localhost:5432"
	@echo "⚡ Cache: Redis on localhost:6379"
	@echo ""
	@echo "To stop services: make stop-services"

# =============================================================================
# OPTION 2: MANUAL SETUP (Advanced Users)
# =============================================================================

setup-manual:
	@echo "🔧 Manual Setup Guide for Movie Theater Project"
	@echo "==============================================="
	@echo ""
	@echo "This will guide you through manual installation."
	@echo "Prerequisites will be installed step by step."
	@echo ""
	@$(MAKE) install-prereq
	@$(MAKE) setup-database
	@$(MAKE) setup-redis
	@$(MAKE) setup-backend
	@$(MAKE) setup-frontend

install-prereq:
	@echo "📋 Installing Prerequisites..."
	@echo ""
	@echo "Please install the following software:"
	@echo ""
	@echo "1. Java 17 or higher"
	@echo "   - Download from: https://adoptium.net/"
	@echo "   - Verify with: java --version"
	@echo ""
	@echo "2. Node.js 18+ and npm"
	@echo "   - Download from: https://nodejs.org/"
	@echo "   - Verify with: node --version && npm --version"
	@echo ""
	@echo "3. PostgreSQL 17+"
	@echo "   - Download from: https://www.postgresql.org/download/"
	@echo "   - Or use Docker: docker run -d --name postgres -e POSTGRES_PASSWORD=123456 -p 5432:5432 postgres:17.5"
	@echo ""
	@echo "4. Redis 7+"
	@echo "   - Windows: Download from https://github.com/microsoftarchive/redis/releases"
	@echo "   - Or use Docker: docker run -d --name redis -p 6379:6379 redis:7-alpine"
	@echo ""
	@echo "5. Maven 3.6+ (Optional - project includes wrapper)"
	@echo "   - Download from: https://maven.apache.org/download.cgi"
	@echo ""
	@echo "All prerequisites listed above. Please install them manually."

setup-database:
	@echo "🗄️ Setting up PostgreSQL Database..."
	@echo ""
	@echo "Database Configuration:"
	@echo "- Host: localhost"
	@echo "- Port: 5432"
	@echo "- Database: postgres"
	@echo "- Username: postgres"
	@echo "- Password: 123456"
	@echo ""
	@echo "The application will automatically create tables on first run."

setup-redis:
	@echo "⚡ Setting up Redis Cache..."
	@echo ""
	@echo "Redis Configuration:"
	@echo "- Host: localhost"
	@echo "- Port: 6379"
	@echo "- No password required"
	@echo ""
	@echo "Make sure Redis is running on localhost:6379"

setup-backend:
	@echo "🔧 Setting up Spring Boot Backend..."
	@echo ""
	@echo "Building and starting backend..."
	cd backEnd/MovieTheater && ./mvnw clean install
	@echo ""
	@echo "Backend built successfully!"
	@echo "To start backend: cd backEnd/MovieTheater && ./mvnw spring-boot:run"
	@echo "Backend will be available at: http://localhost:8080"
	@echo ""

setup-frontend:
	@echo "🌐 Setting up React Frontend..."
	@echo ""
	@echo "Installing dependencies..."
	cd frontEnd/FEMovieTheater && npm install
	@echo ""
	@echo "Frontend dependencies installed!"
	@echo "To start frontend: cd frontEnd/FEMovieTheater && npm run dev"
	@echo "Frontend will be available at: http://localhost:5173"
	@echo ""
	@echo "✅ Manual setup complete!"
	@echo ""
	@echo "To start all services:"
	@echo "1. Start backend: cd backEnd/MovieTheater && ./mvnw spring-boot:run"
	@echo "2. Start frontend: cd frontEnd/FEMovieTheater && npm run dev"

# =============================================================================
# SERVICE MANAGEMENT
# =============================================================================

start-services:
	@echo "🚀 Starting all services..."
	docker-compose up -d
	@echo "Services started with Docker"

stop-services:
	@echo "🛑 Stopping all services..."
	docker-compose down
	@echo "Docker services stopped"

clean:
	@echo "🧹 Cleaning up Docker resources..."
	@echo "This will remove all containers and volumes."
	docker-compose down -v --remove-orphans
	docker system prune -f
	@echo "Cleanup complete!"

# =============================================================================
# DEVELOPMENT HELPERS
# =============================================================================

dev-backend:
	@echo "🔧 Starting backend in development mode..."
	cd backEnd/MovieTheater && ./mvnw spring-boot:run

dev-frontend:
	@echo "🌐 Starting frontend in development mode..."
	cd frontEnd/FEMovieTheater && npm run dev

build-backend:
	@echo "🏗️ Building backend..."
	cd backEnd/MovieTheater && ./mvnw clean package

build-backend-prod:
	@echo "🏗️ Building backend for production (DockerHub)..."
	cd backEnd/MovieTheater && docker build -f Dockerfile.prod -t movie-theater-backend:prod .

build-frontend:
	@echo "🏗️ Building frontend..."
	cd frontEnd/FEMovieTheater && npm run build

test-backend:
	@echo "🧪 Running backend tests..."
	cd backEnd/MovieTheater && ./mvnw test

logs:
	@echo "📋 Showing Docker logs..."
	docker-compose logs -f

status:
	@echo "📊 Service Status:"
	@echo "=================="
	docker-compose ps

# =============================================================================
# MONITORING & LOGS
# =============================================================================

logs-backend:
	@echo "📋 Backend logs..."
	docker-compose logs -f backend

logs-frontend:
	@echo "📋 Frontend logs..."
	docker-compose logs -f frontend

logs-postgres:
	@echo "📋 PostgreSQL logs..."
	docker-compose logs -f postgres

logs-redis:
	@echo "📋 Redis logs..."
	docker-compose logs -f redis

restart:
	@echo "🔄 Restarting all services..."
	docker-compose restart
	@echo "✅ All services restarted!"

restart-backend:
	@echo "🔄 Restarting backend..."
	docker-compose restart backend
	@echo "✅ Backend restarted!"

restart-frontend:
	@echo "🔄 Restarting frontend..."
	docker-compose restart frontend
	@echo "✅ Frontend restarted!"

# =============================================================================
# TROUBLESHOOTING & INFO
# =============================================================================

troubleshoot:
	@echo "🔍 Troubleshooting Guide"
	@echo "========================"
	@echo ""
	@echo "Common Issues:"
	@echo ""
	@echo "1. Port already in use:"
	@echo "   - Check: netstat -an | findstr :8080"
	@echo "   - Kill process: taskkill /PID <pid> /F"
	@echo ""
	@echo "2. Database connection failed:"
	@echo "   - Check PostgreSQL is running: docker-compose ps"
	@echo "   - Verify credentials in application.properties"
	@echo ""
	@echo "3. Redis connection failed:"
	@echo "   - Check Redis is running: docker-compose ps"
	@echo "   - Test connection: docker exec -it movie-theater-redis redis-cli ping"
	@echo ""
	@echo "4. Frontend build errors:"
	@echo "   - Clear cache: cd frontEnd/FEMovieTheater && npm ci"
	@echo "   - Update Node.js to latest LTS"
	@echo ""
	@echo "5. Backend build errors:"
	@echo "   - Check Java version: java --version"
	@echo "   - Clean build: cd backEnd/MovieTheater && ./mvnw clean"
	@echo ""
	@echo "6. Docker issues:"
	@echo "   - Restart Docker Desktop"
	@echo "   - Clean Docker: make clean"
	@echo "   - Check disk space"

info:
	@echo "ℹ️ Project Information"
	@echo "======================"
	@echo "Project: Movie Theater Management System"
	@echo "Backend: Spring Boot 3.5.0 + Java 17"
	@echo "Frontend: React 19 + Vite"
	@echo "Database: PostgreSQL 17.5"
	@echo "Cache: Redis 7"
	@echo ""
	@echo "Default URLs:"
	@echo "- Frontend: http://localhost:5173"
	@echo "- Backend API: http://localhost:8080"
	@echo "- Database: localhost:5432"
	@echo "- Redis: localhost:6379"
	@echo ""
	@echo "Default Credentials:"
	@echo "- DB User: postgres"
	@echo "- DB Password: 123456"
	@echo ""
	@echo "Useful Commands:"
	@echo "- Start: make quick-start"
	@echo "- Stop: make quick-stop"
	@echo "- Logs: make logs"
	@echo "- Status: make status"
	@echo "- Clean: make clean"

# =============================================================================
# UTILITY COMMANDS
# =============================================================================

check-docker:
	@echo "🔍 Checking Docker installation..."
	@docker --version || (echo "❌ Docker not installed" && exit 1)
	@docker-compose --version || (echo "❌ Docker Compose not installed" && exit 1)
	@echo "✅ Docker is installed and ready"

check-ports:
	@echo "🔍 Checking if ports are available..."
	@echo "Port 5432 (PostgreSQL):"
	@netstat -an | findstr :5432 || echo "✅ Port 5432 is available"
	@echo "Port 6379 (Redis):"
	@netstat -an | findstr :6379 || echo "✅ Port 6379 is available"
	@echo "Port 8080 (Backend):"
	@netstat -an | findstr :8080 || echo "✅ Port 8080 is available"
	@echo "Port 5173 (Frontend):"
	@netstat -an | findstr :5173 || echo "✅ Port 5173 is available"

health-check:
	@echo "🏥 Health Check for all services..."
	@echo "Checking if containers are running..."
	docker-compose ps
	@echo ""
	@echo "Testing connectivity..."
	@echo "Frontend: curl -s -o /dev/null -w '%%{http_code}' http://localhost:5173 || echo 'Frontend not responding'"
	@echo "Backend: curl -s -o /dev/null -w '%%{http_code}' http://localhost:8080/actuator/health || echo 'Backend not responding'"
