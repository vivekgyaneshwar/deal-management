package com.example.dealmanagement.web;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.timelimiter.TimeLimiter;
import io.github.resilience4j.timelimiter.TimeLimiterRegistry;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;

@Service
public class CircuitBreakerControllerService {
	private final CircuitBreaker circuitBreaker;
	private final TimeLimiter timeLimiter;
	private final ExecutorService executor;

	public CircuitBreakerControllerService(CircuitBreakerRegistry circuitBreakerRegistry,
								 TimeLimiterRegistry timeLimiterRegistry,
								 ExecutorService customerOperationsExecutor) {
		this.circuitBreaker = circuitBreakerRegistry.circuitBreaker("customerController");
		this.timeLimiter = timeLimiterRegistry.timeLimiter("customerController");
		this.executor = customerOperationsExecutor;
	}

	public <T> ResponseEntity<?> executeWithCircuitBreaker(Supplier<T> operation) {
		try {
			T result = timeLimiter.executeFutureSupplier(
					() -> executor.submit(() -> circuitBreaker.executeSupplier(operation)));
			return ResponseEntity.ok(result);
		} catch (TimeoutException timeout) {
			return error(HttpStatus.GATEWAY_TIMEOUT, "Customer operation timed out");
		} catch (InterruptedException interrupted) {
			Thread.currentThread().interrupt();
			return error(HttpStatus.SERVICE_UNAVAILABLE, "Customer operation was interrupted");
		} catch (ExecutionException executionFailure) {
			Throwable cause = executionFailure.getCause();
			if (cause instanceof CallNotPermittedException) {
				return error(HttpStatus.SERVICE_UNAVAILABLE, "Customer service circuit is open");
			}
			if (cause instanceof RuntimeException runtimeFailure) {
				throw runtimeFailure;
			}
			throw new IllegalStateException("Customer operation failed", cause);
		} catch (CallNotPermittedException | RejectedExecutionException unavailable) {
			return error(HttpStatus.SERVICE_UNAVAILABLE, "Customer service is temporarily unavailable");
		} catch (Exception failure) {
			if (failure instanceof RuntimeException runtimeFailure) {
				throw runtimeFailure;
			}
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Customer operation failed", failure);
		}
	}

	private ResponseEntity<Map<String, String>> error(HttpStatus status, String message) {
		return ResponseEntity.status(status).body(Map.of("error", message));
	}
}
