# Rate-limited API Gateway Middleware (Spring Boot)

This project implements a per-authenticated-user rate limiter:
- Limit: 100 requests / minute per user
- Storage: Redis (uses Lua script for atomic increment + TTL)
- Enforcement: Spring `OncePerRequestFilter` that checks the limit and returns HTTP 429
- Auth: Integrates with Spring Security (demo uses HTTP Basic for quick testing; replace with JWT in production)

## How to run locally

1. Start Redis:
   ```
   docker-compose up -d
   ```

2. Build & run:
   ```
   ./mvnw clean package
   ./mvnw spring-boot:run
   ```

3. Test:
   - Use a basic auth user (configure in security) or add JWT filter.
   - Call `POST http://localhost:8080/api/weather` repeatedly as the same authenticated user.
   - After 100 requests within a minute, you should receive HTTP 429.

## Project structure
See `src/main/java` and `src/test/java` for implementation and unit tests.

## Notes
- The limiter uses Redis EVAL with a small Lua script to atomically increment a per-minute counter and set TTL.
- For production, replace HTTP Basic with JWT authentication and externalize limit/window configuration.

