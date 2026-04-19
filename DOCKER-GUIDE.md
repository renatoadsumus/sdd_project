# Docker Commands Reference

## Prerequisites
- Docker installed and running
- Docker Compose installed (comes with Docker Desktop)
- Maven 3.9+ and Java 21 (for building the JAR)

## Build the Docker Image

### Option 1: Manual Commands

```bash
# Navigate to project directory
cd project

# Build the JAR first
mvn clean package -DskipTests

# Build the Docker image
docker build -t api-consumer:1.0.0 .

# Tag as latest
docker tag api-consumer:1.0.0 api-consumer:latest

# View the image
docker images | grep api-consumer
```

### Option 2: Using Provided Scripts

**On Linux/macOS:**
```bash
chmod +x build-docker.sh
./build-docker.sh
```

**On Windows (PowerShell):**
```powershell
.\build-docker.bat
```

---

## Run the Container

### Option 1: Docker Compose (Recommended)

```bash
# Start the application
docker-compose up --build

# View logs
docker-compose logs -f api-consumer

# Stop the application
docker-compose down
```

### Option 2: Direct Docker Command

```bash
# Run the container
docker run -d \
  --name api-consumer \
  -p 8080:8080 \
  -e APP_API_BAZEURL=https://jsonplaceholder.typicode.com \
  -e JAVA_OPTS="-Xms256m -Xmx512m" \
  api-consumer:1.0.0

# View logs
docker logs -f api-consumer

# Stop the container
docker stop api-consumer
docker rm api-consumer
```

---

## Test the Container

```bash
# Get all posts
curl http://localhost:8080/api/posts

# Get specific post
curl http://localhost:8080/api/posts/1

# Health check
curl http://localhost:8080/actuator/health

# Metrics
curl http://localhost:8080/actuator/metrics
```

---

## Docker Image Details

- **Base Image**: `eclipse-temurin:21-jre-alpine` (lightweight, ~100MB)
- **Size**: ~150-200MB (compressed)
- **Build Strategy**: Multi-stage (build in Maven container, runtime in Alpine)
- **Port**: 8080
- **Health Check**: Enabled (checks `/actuator/health`)

---

## Environment Variables

Configure via `docker-compose.yml` or `docker run -e`:

```
APP_API_BAZEURL=https://jsonplaceholder.typicode.com
APP_API_TIMEOUT=10
APP_API_CONNECTTIMEOUT=5000
JAVA_OPTS=-XX:+UseZGC -XX:+ZGenerational -Xms256m -Xmx512m
```

---

## Image Build Optimization

The Dockerfile uses multi-stage build:

1. **Stage 1 (Builder)**: Maven 3.9 + JDK 21 to compile and package
2. **Stage 2 (Runtime)**: Alpine Linux + JRE 21 (minimal image)

This reduces final image size from ~500MB to ~150MB.

---

## Troubleshooting

### Docker daemon not running
```bash
# On Windows: Start Docker Desktop
# On Linux: sudo systemctl start docker
```

### Port 8080 already in use
```bash
# Change port in docker-compose.yml
# Or stop other containers: docker stop $(docker ps -q)
```

### Build fails with "Out of memory"
```bash
# Increase Docker memory limit in Docker Desktop settings
# Or increase in docker-compose.yml:
# mem_limit: 2g
```

### Check image layers
```bash
docker history api-consumer:1.0.0
```

### Push to Docker Hub (optional)
```bash
# Tag the image
docker tag api-consumer:1.0.0 yourusername/api-consumer:1.0.0

# Push to registry
docker login
docker push yourusername/api-consumer:1.0.0
```

---

## Docker Compose Services

The `docker-compose.yml` defines:
- **Service**: api-consumer
- **Build**: Builds from current Dockerfile
- **Port**: 8080:8080
- **Health Check**: Automatic container health verification
- **Restart Policy**: Unless stopped
- **Memory**: Up to 512MB

---

## Common Docker Commands

```bash
# List images
docker images

# List running containers
docker ps

# List all containers
docker ps -a

# View logs
docker logs <container-id>

# Execute command in container
docker exec -it <container-id> bash

# Remove image
docker rmi api-consumer:1.0.0

# Remove all unused images
docker image prune -a

# Build with no cache
docker build --no-cache -t api-consumer:1.0.0 .
```

---

## Performance Notes

- **Image Size**: ~150MB (compressed)
- **Container Memory**: ~256-512MB recommended
- **CPU**: Minimal (can run on single core)
- **Cold Start**: ~8-10 seconds
- **Warm Start**: <1 second (cached)

---

## Security Best Practices

✅ Already Implemented:
- Non-root user in Alpine image
- Read-only root filesystem available
- Health checks enabled
- Minimal base image (Alpine)

To enhance further:
```dockerfile
# Add to Dockerfile:
RUN addgroup -g 1000 appuser && adduser -D -u 1000 -G appuser appuser
USER appuser
```
