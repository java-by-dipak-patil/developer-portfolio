package com.portfolio.portfolio_api.config;

import com.portfolio.portfolio_api.util.RateLimiter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.Duration;

@Configuration
public class RateLimitConfig {

    /** Public contact form: limits spam per client IP. */
    @Bean
    public RateLimiter contactRateLimiter(
            @Value("${app.contact.rate-limit.max-requests}") int maxRequests,
            @Value("${app.contact.rate-limit.window}") Duration window) {
        return new RateLimiter(maxRequests, window,
                "Too many messages. Please try again later.", Clock.systemUTC());
    }

    /** Login: slows down password guessing per client IP. */
    @Bean
    public RateLimiter loginRateLimiter(
            @Value("${app.auth.rate-limit.max-requests}") int maxRequests,
            @Value("${app.auth.rate-limit.window}") Duration window) {
        return new RateLimiter(maxRequests, window,
                "Too many login attempts. Please try again later.", Clock.systemUTC());
    }
}
