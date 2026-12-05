package ru.itmo.sharely.core.integration;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import io.github.resilience4j.timelimiter.TimeLimiter;
import io.github.resilience4j.timelimiter.TimeLimiterRegistry;
import jakarta.annotation.PreDestroy;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import ru.itmo.sharely.core.entity.OutboxEvent;
import ru.itmo.sharely.core.service.auth.TokenService;

import java.net.http.HttpClient;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class ServiceClient {

    private static final int EXECUTOR_THREADS = 4;

    private final IntegrationProperties properties;
    private final TokenService tokenService;
    private final CircuitBreakerRegistry circuitBreakers;
    private final RetryRegistry retries;
    private final TimeLimiterRegistry timeLimiters;
    private final RestClient restClient;
    private final ExecutorService executor = Executors.newFixedThreadPool(EXECUTOR_THREADS, runnable -> {
        Thread thread = new Thread(runnable, "service-client");
        thread.setDaemon(true);
        return thread;
    });
    private final AtomicReference<ServiceToken> serviceToken = new AtomicReference<>();

    public ServiceClient(IntegrationProperties properties, TokenService tokenService,
                         CircuitBreakerRegistry circuitBreakers, RetryRegistry retries,
                         TimeLimiterRegistry timeLimiters, RestClient.Builder restClientBuilder) {
        this.properties = properties;
        this.tokenService = tokenService;
        this.circuitBreakers = circuitBreakers;
        this.retries = retries;
        this.timeLimiters = timeLimiters;
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(properties.connectTimeout()).build());
        requestFactory.setReadTimeout(properties.readTimeout());
        this.restClient = restClientBuilder.requestFactory(requestFactory).build();
    }

    public void deliver(OutboxEvent event) {
        String name = instanceName(event.getTarget());
        TimeLimiter timeLimiter = timeLimiters.timeLimiter(name);
        CircuitBreaker circuitBreaker = circuitBreakers.circuitBreaker(name);
        Retry retry = retries.retry(name);

        Callable<Void> limited = TimeLimiter.decorateFutureSupplier(timeLimiter,
                () -> CompletableFuture.runAsync(() -> post(event), executor));
        Callable<Void> protectedCall = Retry.decorateCallable(retry,
                CircuitBreaker.decorateCallable(circuitBreaker, limited));
        try {
            protectedCall.call();
        } catch (RuntimeException e) {
            throw unwrap(e);
        } catch (TimeoutException e) {
            throw new ServiceUnavailableException("Сервис не ответил за отведенное время", e);
        } catch (Exception e) {
            throw new ServiceUnavailableException("Ошибка вызова сервиса", e);
        }
    }

    public static String instanceName(OutboxEvent.Target target) {
        return target.name().toLowerCase(Locale.ROOT);
    }

    private void post(OutboxEvent event) {
        try {
            restClient.post()
                    .uri(properties.url(event.getTarget()).resolve("/api/events"))
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken())
                    .header("Idempotency-Key", "outbox-" + event.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("id", event.getId(), "type", event.getEventType(), "payload", event.getPayload()))
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpStatusCodeException e) {
            if (e.getStatusCode().isSameCodeAs(HttpStatus.CONFLICT)) {
                return;
            }
            if (e.getStatusCode().is4xxClientError()) {
                throw new EventRejectedException("Сервис отклонил событие: " + e.getStatusCode().value(), e);
            }
            throw new ServiceUnavailableException("Сервис вернул ошибку " + e.getStatusCode().value(), e);
        } catch (ResourceAccessException e) {
            throw new ServiceUnavailableException("Сервис недоступен", e);
        }
    }

    private String serviceToken() {
        ServiceToken current = serviceToken.get();
        Instant refreshAt = Instant.now().plus(properties.serviceTokenTtl().dividedBy(5));
        if (current == null || current.expiresAt().isBefore(refreshAt)) {
            current = new ServiceToken(tokenService.issueServiceToken(properties.serviceTokenTtl()),
                    Instant.now().plus(properties.serviceTokenTtl()));
            serviceToken.set(current);
        }
        return current.value();
    }

    private static RuntimeException unwrap(RuntimeException e) {
        Throwable cause = e;
        while ((cause instanceof CompletionException || cause instanceof ExecutionException)
                && cause.getCause() != null) {
            cause = cause.getCause();
        }
        return cause instanceof RuntimeException runtime ? runtime
                : new ServiceUnavailableException("Ошибка вызова сервиса", cause);
    }

    @PreDestroy
    void shutdown() {
        executor.shutdownNow();
    }

    private record ServiceToken(String value, Instant expiresAt) {
    }
}
