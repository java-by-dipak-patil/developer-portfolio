package com.portfolio.portfolio_api.util;

import com.portfolio.portfolio_api.exception.RateLimitExceededException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sliding-window rate limit: at most {@code maxRequests} per client key within {@code window}.
 * <p>
 * In-memory, so limits reset on restart and aren't shared between instances. That's fine
 * for a single-instance portfolio; a multi-instance deployment would move this to Redis
 * or the API gateway. Instances are defined as beans in {@code RateLimitConfig}.
 */
public class RateLimiter {

    private static final int CLEANUP_THRESHOLD = 10_000;

    private final int maxRequests;
    private final Duration window;
    private final String message;
    private final Clock clock;
    private final Map<String, Deque<Instant>> requestsByClient = new ConcurrentHashMap<>();

    public RateLimiter(int maxRequests, Duration window, String message, Clock clock) {
        this.maxRequests = maxRequests;
        this.window = window;
        this.message = message;
        this.clock = clock;
    }

    /**
     * Records one request for the client, or throws {@link RateLimitExceededException} if over the limit.
     */
    public void checkAndRecord(String clientKey) {
        Instant now = clock.instant();
        Instant windowStart = now.minus(window);

        Deque<Instant> timestamps = requestsByClient.computeIfAbsent(clientKey, key -> new ArrayDeque<>());
        synchronized (timestamps) {
            while (!timestamps.isEmpty() && !timestamps.peekFirst().isAfter(windowStart)) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= maxRequests) {
                Instant oldest = timestamps.peekFirst();
                long retryAfter = Math.max(1, Duration.between(now, oldest.plus(window)).toSeconds());
                throw new RateLimitExceededException(message, retryAfter);
            }
            timestamps.addLast(now);
        }

        // Keep memory bounded: occasionally drop clients with no recent activity.
        if (requestsByClient.size() > CLEANUP_THRESHOLD) {
            requestsByClient.entrySet().removeIf(entry -> {
                synchronized (entry.getValue()) {
                    Instant last = entry.getValue().peekLast();
                    return last == null || !last.isAfter(windowStart);
                }
            });
        }
    }
}
