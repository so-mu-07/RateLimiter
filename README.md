# Rate-Limited API Gateway

## Overview

This project is a **Rate-Limited API Gateway** built with **Java Spring Boot**. Its purpose is to control how many requests a client can make to backend APIs within a specific time frame. This prevents abuse, protects resources, and ensures system stability. The gateway works alongside **JWT authentication** and uses **Redis** for efficient rate limiting.

---

## Design Decisions

* **Middleware Approach:**
  Rate limiting is handled at the gateway level instead of inside individual APIs. This centralizes control, makes maintenance easier, and reduces redundancy.

* **Redis for Rate Limiting:**
  Redis is used as an in-memory store to keep track of request counts. It supports fast, atomic operations, and automatically resets counters after the configured time window.

* **JWT Authentication:**
  JWT tokens uniquely identify users, allowing us to apply rate limits on a per-user basis rather than globally.

* **Sliding/Fixed Window Algorithm:**
  We use Redis commands like `INCR` and `EXPIRE` to implement rate limiting in a simple yet effective way.

* **Extensibility:**
  The system can easily support different rate limits for various endpoints, users, or subscription plans.

---

## Technology Choices

* **Java Spring Boot:** Robust framework for building RESTful APIs and middleware.
* **Redis:** High-performance in-memory store for request counters.
* **Lombok:** Reduces boilerplate code.
* **JWT:** Stateless authentication mechanism.
* **Docker (Optional):** Simplifies Redis deployment for local testing.

---

## Assumptions

1. Users are authenticated via JWT; unauthenticated requests are rejected.
2. Rate limiting is applied per user/token.
3. Redis is available and properly configured.
4. Default limit: 100 requests per minute per user (configurable).
5. If Redis is unavailable, the system allows requests but logs the events (fail-open).
6. Rate-limiting counters do not need to persist beyond their expiration in Redis.

---

## Configuration

* **Redis Connection**

```yaml
spring:
  redis:
    host: localhost
    port: 6379
```

* **Rate Limit Settings**

```yaml
rate-limit:
  requests: 100
  window-seconds: 60
```

---

## Project Structure

```
src/main/java/com/example/ratelimiter
│
├── controller/        # API endpoints
├── limiter/           # Redis rate limiter logic
├── middleware/        # Interceptors for rate limiting
├── config/            # Redis and security configuration
├── bean/              # Request models and DTOs
└── exception/         # Custom exception handling
```

---

## How to Run

1. Start Redis (locally or via Docker):

```bash
docker run -p 6379:6379 redis
```

2. Build and run the Spring Boot application:

```bash
mvn clean install
mvn spring-boot:run
```

3. Test the APIs using JWT tokens and observe rate limiting in action.

---

## Testing

* Use **Postman** or **curl** to send multiple requests.
* Requests exceeding the limit will return a `429 TOO MANY REQUESTS` response.
* Redis keeps track of request counts per user.

---

## Future Improvements

* Dynamic rate limits based on user subscription.
* Support for distributed rate limiting across multiple gateway instances.
* Integration with monitoring tools for analytics.
* Configurable fallback strategy if Redis is down.
