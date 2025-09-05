package com.example.ratelimit.limiter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;

public class RedisRateLimiterTest {

    private StringRedisTemplate redisTemplate;
    private RedisRateLimiter rateLimiter;

    @BeforeEach
    public void setUp() {
        // Mock Redis template
        redisTemplate = mock(StringRedisTemplate.class);
        // Limit: 3 requests per 60 seconds for testing
        rateLimiter = new RedisRateLimiter(redisTemplate, 3, 60);
    }

    /**
     * Test that requests are allowed while under the rate limit.
     */
    @Test
    public void allowed_whenUnderLimit() {
        // Simulate Redis returning counts 1, 2, 3
        when(redisTemplate.execute(any(RedisScript.class), anyList(), any()))
                .thenReturn(1L, 2L, 3L);

        assertTrue(rateLimiter.isAllowed("user1"));
        assertTrue(rateLimiter.isAllowed("user1"));
        assertTrue(rateLimiter.isAllowed("user1"));
    }

    /**
     * Test that requests are blocked once the rate limit is exceeded.
     */
    @Test
    public void blocked_whenExceedsLimit() {
        // Simulate Redis returning counts 1, 2, 3, 4
        when(redisTemplate.execute(any(RedisScript.class), anyList(), any()))
                .thenReturn(1L, 2L, 3L, 4L);

        assertTrue(rateLimiter.isAllowed("user1"));
        assertTrue(rateLimiter.isAllowed("user1"));
        assertTrue(rateLimiter.isAllowed("user1"));
        assertFalse(rateLimiter.isAllowed("user1")); // 4th call blocked
    }

    /**
     * Test that rate limiter fails closed when Redis returns null.
     */
    @Test
    public void returnsFalse_onRedisFailure() {
        when(redisTemplate.execute(any(RedisScript.class), anyList(), any()))
                .thenReturn(null);

        assertFalse(rateLimiter.isAllowed("user1"));
    }
}
