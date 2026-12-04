package tn.stationski.registration;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.function.Supplier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
class ResilientLookup {
    private final CircuitBreakerRegistry breakers;
    private final RateLimiterRegistry limiters;
    private final RetryRegistry retries;
    private final MeterRegistry metrics;

    ResilientLookup(CircuitBreakerRegistry breakers, RateLimiterRegistry limiters, RetryRegistry retries,
                    MeterRegistry metrics) {
        this.breakers = breakers;
        this.limiters = limiters;
        this.retries = retries;
        this.metrics = metrics;
    }

    <T> T get(String dependency, Supplier<T> request) {
        // RESILIENCE4J : limite → circuit breaker → retry sur la lecture REST, jamais sur la commande Axon.
        CircuitBreaker breaker = breakers.circuitBreaker(dependency);
        Supplier<T> attempts = Retry.decorateSupplier(retries.retry(dependency), () -> {
            try {
                return request.get();
            } catch (FeignException.NotFound ex) {
                return null;
            }
        });
        T result;
        try {
            result = RateLimiter.decorateSupplier(limiters.rateLimiter(dependency),
                    CircuitBreaker.decorateSupplier(breaker, attempts)).get();
        } catch (RequestNotPermitted ex) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Limite : 5 requêtes par seconde");
        } catch (RuntimeException ex) {
            return fallback(dependency, breaker, ex);
        }
        if (result == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Skieur ou cours introuvable");
        }
        return result;
    }

    private <T> T fallback(String dependency, CircuitBreaker breaker, RuntimeException cause) {
        // FALLBACK / MICROMETER : compte l'échec et renvoie 503, pas de faux succès.
        metrics.counter("station.lookup.fallback", "dependency", dependency).increment();
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                dependency + " indisponible — circuit " + breaker.getState() + ". Réessayez plus tard.", cause);
    }
}
