package com.portfolio.portfolio_api.util;

import com.portfolio.portfolio_api.exception.RateLimitExceededException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RateLimiterTest {

    private final MutableClock clock = new MutableClock(Instant.parse("2026-01-01T10:00:00Z"));
    private final RateLimiter limiter = new RateLimiter(3, Duration.ofHours(1), "Slow down", clock);

    @Test
    void allowsUpToTheLimitThenRejectsWithRetryAfter() {
        limiter.checkAndRecord("1.1.1.1");
        clock.advance(Duration.ofMinutes(10));
        limiter.checkAndRecord("1.1.1.1");
        limiter.checkAndRecord("1.1.1.1");

        assertThatThrownBy(() -> limiter.checkAndRecord("1.1.1.1"))
                .isInstanceOf(RateLimitExceededException.class)
                .hasMessage("Slow down")
                .satisfies(ex -> assertThat(((RateLimitExceededException) ex).getRetryAfterSeconds())
                        .isEqualTo(Duration.ofMinutes(50).toSeconds()));
    }

    @Test
    void windowSlidesSoOldRequestsStopCounting() {
        limiter.checkAndRecord("1.1.1.1");
        limiter.checkAndRecord("1.1.1.1");
        limiter.checkAndRecord("1.1.1.1");

        clock.advance(Duration.ofHours(1).plusSeconds(1));

        assertThatCode(() -> limiter.checkAndRecord("1.1.1.1")).doesNotThrowAnyException();
    }

    @Test
    void clientsAreLimitedIndependently() {
        limiter.checkAndRecord("1.1.1.1");
        limiter.checkAndRecord("1.1.1.1");
        limiter.checkAndRecord("1.1.1.1");

        assertThatCode(() -> limiter.checkAndRecord("2.2.2.2")).doesNotThrowAnyException();
    }

    private static final class MutableClock extends Clock {
        private Instant now;

        MutableClock(Instant start) {
            this.now = start;
        }

        void advance(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public java.time.ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }
    }
}
