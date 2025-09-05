package com.example.ratelimit.limiter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Collections;

@Component
public class RedisRateLimiter {

    private final StringRedisTemplate redisTemplate;
    private final DefaultRedisScript<Long> script;
    private final int limit;
    private final int windowSeconds;

    private static final String LUA_SCRIPT =
            "local current = redis.call('INCR', KEYS[1])\n" +
                    "if tonumber(current) == 1 then\n" +
                    "  redis.call('EXPIRE', KEYS[1], ARGV[1])\n" +
                    "end\n" +
                    "return current";

    public RedisRateLimiter(
            StringRedisTemplate redisTemplate,
            @Value("${ratelimit.limit:5}") int limit,
            @Value("${ratelimit.window-seconds:60}") int windowSeconds) {
        this.redisTemplate = redisTemplate;
        this.limit = limit;
        this.windowSeconds = windowSeconds;

        // Initialize the Redis Lua script
        this.script = new DefaultRedisScript<>();
        this.script.setScriptText(LUA_SCRIPT);
        this.script.setResultType(Long.class);
    }

    /**
     * Builds a Redis key for a user based on current UTC minute.
     *
     * @param userId the user identifier
     * @return Redis key as string
     */
    private String buildKey(String userId) {
        String currentMinute = DateTimeFormatter.ofPattern("yyyyMMddHHmm")
                .withZone(ZoneOffset.UTC)
                .format(Instant.now());
        return "rate:" + userId + ":" + currentMinute;
    }

    /**
     * Checks if a user is allowed to perform an action based on rate limits.
     *
     * @param userId the user identifier
     * @return true if allowed, false otherwise
     */
    public boolean isAllowed(String userId) {
        String key = buildKey(userId);

        Long count = redisTemplate.execute(
                script,
                Collections.singletonList(key),
                String.valueOf(windowSeconds)
        );

        if (count == null) {
            // Fail-closed: deny access if Redis operation fails
            return false;
        }

        return count <= limit;
    }

    public int getLimit() {
        return limit;
    }
}
