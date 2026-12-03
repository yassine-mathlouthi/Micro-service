package tn.stationski.registration;

import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

class ResilientLookupTest {
    private final SimpleMeterRegistry metrics = new SimpleMeterRegistry();
    private final ResilientLookup lookup = new ResilientLookup(
            CircuitBreakerRegistry.of(CircuitBreakerConfig.custom().slidingWindowSize(3).minimumNumberOfCalls(3).build()),
            RateLimiterRegistry.of(RateLimiterConfig.custom().limitForPeriod(5)
                    .limitRefreshPeriod(Duration.ofSeconds(10)).timeoutDuration(Duration.ZERO).build()),
            RetryRegistry.of(RetryConfig.custom().maxAttempts(3).waitDuration(Duration.ZERO).build()),
            metrics);

    @Test
    void retriesReadAndStopsCallingWhenCircuitOpens() {
        AtomicInteger calls = new AtomicInteger();
        for (int i = 0; i < 3; i++) {
            var error = assertThrows(ResponseStatusException.class, () -> lookup.get("course", () -> {
                calls.incrementAndGet();
                throw new IllegalStateException("service down");
            }));
            assertEquals(HttpStatus.SERVICE_UNAVAILABLE, error.getStatusCode());
        }
        assertEquals(9, calls.get());
        var blocked = assertThrows(ResponseStatusException.class, () -> lookup.get("course", calls::incrementAndGet));
        assertTrue(blocked.getReason().contains("OPEN"));
        assertEquals(9, calls.get());
        assertEquals(4, metrics.get("station.lookup.fallback").tag("dependency", "course").counter().count());
    }

    @Test
    void rejectsSixthCallWithoutCallingDependency() {
        AtomicInteger calls = new AtomicInteger();
        for (int i = 1; i <= 5; i++) assertEquals(i, lookup.get("course", calls::incrementAndGet));
        var blocked = assertThrows(ResponseStatusException.class, () -> lookup.get("course", calls::incrementAndGet));
        assertEquals(HttpStatus.TOO_MANY_REQUESTS, blocked.getStatusCode());
        assertEquals(5, calls.get());
    }
}
