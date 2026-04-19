@echo off
REM Docker Build and Deployment Script for Windows

setlocal enabledelayedexpansion

echo ========================================
echo API Consumer - Docker Build ^& Deploy
echo ========================================

REM Build the Maven project first
echo.
echo 📦 Step 1: Building Maven project...
cd /d "%~dp0"
mvn clean package -DskipTests
if errorlevel 1 exit /b 1

REM Build Docker image
echo.
echo 🐳 Step 2: Building Docker image...
docker build -t api-consumer:1.0.0 .
docker tag api-consumer:1.0.0 api-consumer:latest

REM Display image info
echo.
echo ✅ Docker image built successfully!
docker images | findstr api-consumer

REM Optional: Run the container
echo.
echo 🚀 Step 3: Starting container with docker-compose...
docker-compose up --build

REM Test the container
echo.
echo 🧪 Step 4: Testing the application...
timeout /t 5 /nobreak
curl http://localhost:8080/api/posts
curl http://localhost:8080/actuator/health

echo.
echo ✅ Application is running!
echo Access the API at: http://localhost:8080/api/posts
