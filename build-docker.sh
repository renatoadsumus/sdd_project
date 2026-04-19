#!/bin/bash
# Docker Build and Deployment Script for API Consumer Application

set -e

echo "========================================"
echo "API Consumer - Docker Build & Deploy"
echo "========================================"

# Build the Maven project first
echo ""
echo "📦 Step 1: Building Maven project..."
mvn clean package -DskipTests

# Build Docker image
echo ""
echo "🐳 Step 2: Building Docker image..."
docker build -t api-consumer:1.0.0 .
docker tag api-consumer:1.0.0 api-consumer:latest

# Display image info
echo ""
echo "✅ Docker image built successfully!"
docker images | grep api-consumer

# Optional: Run the container
echo ""
echo "🚀 Step 3: Starting container with docker-compose..."
docker-compose up --build

# Test the container
echo ""
echo "🧪 Step 4: Testing the application..."
sleep 5
curl http://localhost:8080/api/posts | head -20
curl http://localhost:8080/actuator/health

echo ""
echo "✅ Application is running!"
echo "Access the API at: http://localhost:8080/api/posts"
