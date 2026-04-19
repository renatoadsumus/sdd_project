# API Consumer Application

High-performance Spring Boot 3.x application that consumes external APIs using reactive patterns.

## Features

- **Reactive Architecture**: Built with Spring WebFlux for non-blocking I/O
- **Performance**: 
  - Connection pooling with Reactor Netty
  - In-memory caching with Spring Cache
  - Retry logic with exponential backoff
  - Java 21 with virtual threads support
- **Observability**: Metrics via Micrometer & structured logging
- **Health Checks**: Spring Boot Actuator endpoints
- **Docker**: Multi-stage build for optimized container images

## API Endpoints

- `GET /api/posts` - Fetch all posts from JSONPlaceholder API
- `GET /api/posts/{id}` - Fetch a specific post by ID
- `GET /actuator/health` - Health check endpoint
- `GET /actuator/metrics` - Application metrics

## Quick Start

### Prerequisites
- Java 21
- Maven 3.9+
- Docker (optional)

### Build & Run

```bash
# Build the application
mvn clean package

# Run the application
java -jar target/api-consumer-1.0.0.jar

# Access the API
curl http://localhost:8080/api/posts
curl http://localhost:8080/api/posts/1
curl http://localhost:8080/actuator/health
```

### Docker

```bash
# Build and run with Docker Compose
docker-compose up --build

# Access the application
curl http://localhost:8080/api/posts
```

## Configuration

Edit `src/main/resources/application.properties`:

- `app.api.baseUrl` - External API base URL
- `app.api.timeout` - HTTP request timeout (seconds)
- `app.api.connectTimeout` - Connection timeout (milliseconds)
- `spring.cache.type` - Cache type (simple = in-memory)

## Architecture

```
Controller (PostController)
    ↓
Service (PostService) - Caching layer
    ↓
Repository (PostRepository) - WebClient integration
    ↓
External API (JSONPlaceholder)
```

## Performance Features

1. **Connection Pooling**: Max 500 connections, 20-second idle timeout
2. **Retry Logic**: 3 retries with exponential backoff (1s → 5s max)
3. **Caching**: In-memory cache for API responses
4. **Virtual Threads**: Enabled for lightweight concurrency (Java 21)
5. **Timeouts**: Configurable connection and request timeouts

## Monitoring

Access metrics at `http://localhost:8080/actuator/metrics` and health at `http://localhost:8080/actuator/health`
