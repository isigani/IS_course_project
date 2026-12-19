package ru.itmo.sharely.core.integration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import ru.itmo.sharely.core.entity.system.OutboxEvent;

import java.net.URI;
import java.time.Duration;

@ConfigurationProperties(prefix = "sharely.integration")
public record IntegrationProperties(
        @DefaultValue("http") String transport,
        @DefaultValue("http://localhost:19081") URI paymentUrl,
        @DefaultValue("http://localhost:19082") URI ratingUrl,
        @DefaultValue("http://localhost:19083") URI notifyUrl,
        @DefaultValue("localhost:19091") String paymentGrpc,
        @DefaultValue("localhost:19092") String ratingGrpc,
        @DefaultValue("localhost:19093") String notifyGrpc,
        @DefaultValue("2s") Duration connectTimeout,
        @DefaultValue("10s") Duration readTimeout,
        @DefaultValue("5m") Duration serviceTokenTtl,
        @DefaultValue Outbox outbox
) {

    public boolean useGrpc() {
        return "grpc".equalsIgnoreCase(transport);
    }

    public URI url(OutboxEvent.Target target) {
        return switch (target) {
            case PAYMENT -> paymentUrl;
            case RATING -> ratingUrl;
            case NOTIFY -> notifyUrl;
        };
    }

    public String grpcTarget(OutboxEvent.Target target) {
        return switch (target) {
            case PAYMENT -> paymentGrpc;
            case RATING -> ratingGrpc;
            case NOTIFY -> notifyGrpc;
        };
    }

    public record Outbox(
            @DefaultValue("50") int batchSize,
            @DefaultValue("50") int maxAttempts,
            @DefaultValue("10s") Duration baseBackoff,
            @DefaultValue("30m") Duration maxBackoff
    ) {

        public Duration backoff(int attempts) {
            Duration delay = baseBackoff.multipliedBy(1L << Math.min(attempts - 1, 20));
            return delay.compareTo(maxBackoff) > 0 ? maxBackoff : delay;
        }
    }
}
