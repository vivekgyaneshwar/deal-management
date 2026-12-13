package com.example.dealmanagement.web;

import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import io.github.resilience4j.timelimiter.TimeLimiterRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DemoControllerServiceTest {
    private final ExecutorService executor = Executors.newFixedThreadPool(2);

    @AfterEach
    void shutDownExecutor() {
        executor.shutdownNow();
    }

    @Test
    void returnsGatewayTimeoutWhenOperationExceedsDeadline() {
        CircuitBreakerControllerService service = service(
                CircuitBreakerConfig.ofDefaults(),
                TimeLimiterConfig.custom()
                        .timeoutDuration(Duration.ofMillis(50))
                        .cancelRunningFuture(true)
                        .build());

        ResponseEntity<?> response = service.executeWithCircuitBreaker(() -> {
            try {
                Thread.sleep(1_000);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(interrupted);
            }
            return "finished";
        });

        assertEquals(HttpStatus.GATEWAY_TIMEOUT, response.getStatusCode());
    }

    @Test
    void opensCircuitAfterFailureThresholdAndReturnsServiceUnavailable() {
        CircuitBreakerConfig breakerConfig = CircuitBreakerConfig.custom()
                .slidingWindowSize(2)
                .minimumNumberOfCalls(2)
                .failureRateThreshold(50)
                .build();
        CircuitBreakerControllerService service = service(
                breakerConfig,
                TimeLimiterConfig.custom().timeoutDuration(Duration.ofSeconds(1)).build());

        for (int i = 0; i < 2; i++) {
            assertThrows(IllegalArgumentException.class,
                    () -> service.executeWithCircuitBreaker(() -> {
                        throw new IllegalArgumentException("operation failed");
                    }));
        }

        ResponseEntity<?> response = service.executeWithCircuitBreaker(() -> "unavailable");

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
    }

    private CircuitBreakerControllerService service(CircuitBreakerConfig breakerConfig, TimeLimiterConfig timeLimiterConfig) {
        return new CircuitBreakerControllerService(
                CircuitBreakerRegistry.of(breakerConfig),
                TimeLimiterRegistry.of(timeLimiterConfig),
                executor);
    }
}
