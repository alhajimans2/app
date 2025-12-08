@echo off
REM Agri-Connect Setup Script for Windows
REM This script helps set up the Agri-Connect project

echo.
echo 🌾 Welcome to Agri-Connect Setup
echo ================================
echo.

REM Check if Docker is installed
docker --version >nul 2>&1
if errorlevel 1 (
    echo ❌ Docker is not installed. Please install Docker Desktop.
    echo    Visit: https://www.docker.com/products/docker-desktop
    pause
    exit /b 1
)

echo ✅ Docker is installed

REM Check if Docker Compose is installed
docker-compose --version >nul 2>&1
if errorlevel 1 (
    echo ❌ Docker Compose is not installed.
    echo    Docker Compose usually comes with Docker Desktop.
    pause
    exit /b 1
)

echo ✅ Docker Compose is installed
echo.

REM Create .env file if it doesn't exist
if not exist .env (
    echo 📝 Creating .env file...
    copy .env.example .env
    echo ⚠️  Please edit .env file and add your Twilio credentials
) else (
    echo ✅ .env file already exists
)

echo.
echo 🔨 Building and starting services...
docker-compose up -d

REM Wait for services
echo.
echo ⏳ Waiting for services to be ready...
timeout /t 30 /nobreak

echo.
echo ✅ Services should be running now!
echo.
echo 📱 Access the application:
echo    Frontend: http://localhost:4200
echo    Backend:  http://localhost:8080/api
echo    API Docs: http://localhost:8080/api/swagger-ui.html
echo.
echo 📊 View logs:
echo    docker-compose logs -f
echo.
echo 🛑 Stop services:
echo    docker-compose down
echo.

pause
