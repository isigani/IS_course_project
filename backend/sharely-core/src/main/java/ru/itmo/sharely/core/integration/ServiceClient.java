package ru.itmo.sharely.core.integration;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import io.github.resilience4j.timelimiter.TimeLimiter;
import io.github.resilience4j.timelimiter.TimeLimiterRegistry;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import ru.itmo.sharely.common.events.GrpcEventClient;
import ru.itmo.sharely.core.entity.system.OutboxEvent;
import ru.itmo.sharely.core.service.auth.TokenService;

import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;

@Component
@RequiredArgsConstructor
public class ServiceClient {

    private final IntegrationProperties properties;
    private final TokenService tokenService;
    private final CircuitBreakerRegistry circuitBreakers;
    private final RetryRegistry retries;
    private final TimeLimiterRegistry timeLimiters;
    private final RestClient restClient;
    private final GrpcEventClient grpcClient;
    private final ObjectMapper objectMapper;
    private final ExecutorService executor;
    private final AtomicReference<ServiceToken> serviceToken = new AtomicReference<>();

    public void deliver(OutboxEvent event) {
        String name = instanceName(event.getTarget());
        TimeLimiter timeLimiter = timeLimiters.timeLimiter(name);
        CircuitBreaker circuitBreaker = circuitBreakers.circuitBreaker(name);
        Retry retry = retries.retry(name);

        Callable<Void> limited = TimeLimiter.decorateFutureSupplier(timeLimiter,
                () -> CompletableFuture.runAsync(() -> send(event), executor));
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

    private void send(OutboxEvent event) {
        if (properties.useGrpc()) {
            sendGrpc(event);
        } else {
            post(event);
        }
    }

    private void sendGrpc(OutboxEvent event) {
        try {
            String payloadJson = objectMapper.writeValueAsString(event.getPayload());
            grpcClient.deliver(
                    properties.grpcTarget(event.getTarget()),
                    event.getId(),
                    event.getEventType(),
                    payloadJson,
                    "outbox-" + event.getId(),
                    serviceToken()
            );
        } catch (JsonProcessingException e) {
            throw new EventRejectedException("Не удалось сериализовать событие", e);
        } catch (StatusRuntimeException e) {
            Status.Code code = e.getStatus().getCode();
            if (code == Status.Code.ALREADY_EXISTS) {
                return;
            }
            if (code == Status.Code.INVALID_ARGUMENT) {
                throw new EventRejectedException("Сервис отклонил событие по gRPC: " + e.getStatus().getDescription(), e);
            }
            throw new ServiceUnavailableException("gRPC ошибка " + code + ": " + e.getStatus().getDescription(), e);
        }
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
            if (e.getStatusCode().isSameCodeAs(HttpStatus.BAD_REQUEST)
                    || e.getStatusCode().isSameCodeAs(HttpStatus.UNPROCESSABLE_ENTITY)) {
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

    private record ServiceToken(String value, Instant expiresAt) {
    }
}
