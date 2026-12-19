package ru.itmo.sharely.common.events;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;
import ru.itmo.sharely.common.security.JwtConfig;
import ru.itmo.sharely.common.security.Roles;
import ru.itmo.sharely.common.security.SecurityProperties;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@EnableScheduling
@ConditionalOnProperty(name = "sharely.events.core-url")
public class OutgoingEventDispatcher {

    private static final int BATCH = 50;
    private static final Duration TOKEN_TTL = Duration.ofMinutes(5);
    private static final Duration MAX_BACKOFF = Duration.ofMinutes(30);

    private final JdbcClient jdbc;
    private final TransactionTemplate tx;
    private final JwtEncoder jwtEncoder;
    private final SecurityProperties security;
    private final GrpcEventClient grpcClient;
    private final RestClient restClient;
    private final URI coreUrl;
    private final String coreGrpc;
    private final String serviceName;

    public OutgoingEventDispatcher(JdbcClient jdbc, TransactionTemplate tx, JwtEncoder jwtEncoder,
                                   SecurityProperties security, GrpcEventClient grpcClient,
                                   @Value("${sharely.events.core-url}") URI coreUrl,
                                   @Value("${sharely.events.core-grpc:}") String coreGrpc,
                                   @Value("${spring.application.name:sharely-service}") String serviceName) {
        this.jdbc = jdbc;
        this.tx = tx;
        this.jwtEncoder = jwtEncoder;
        this.security = security;
        this.grpcClient = grpcClient;
        this.coreUrl = coreUrl;
        this.coreGrpc = coreGrpc == null ? "" : coreGrpc.trim();
        this.serviceName = serviceName;
        this.restClient = RestClient.create();
    }

    @Scheduled(fixedDelayString = "${sharely.events.poll-interval:5s}")
    public void dispatch() {
        List<Pending> batch = tx.execute(status -> jdbc.sql("""
                        SELECT id, event_type, payload::TEXT AS payload, attempts FROM event_outbox
                        WHERE sent_at IS NULL AND rejected_at IS NULL AND next_attempt_at <= NOW()
                        ORDER BY id LIMIT ?
                        FOR UPDATE SKIP LOCKED""")
                .param(BATCH)
                .query((rs, row) -> new Pending(rs.getLong("id"), rs.getString("event_type"),
                        rs.getString("payload"), rs.getInt("attempts")))
                .list());
        if (batch == null || batch.isEmpty()) {
            return;
        }
        String token = token();
        for (Pending event : batch) {
            try {
                send(event, token);
                jdbc.sql("UPDATE event_outbox SET sent_at = NOW(), last_error = NULL WHERE id = ?")
                        .param(event.id()).update();
            } catch (StatusRuntimeException e) {
                Status.Code code = e.getStatus().getCode();
                if (code == Status.Code.ALREADY_EXISTS) {
                    jdbc.sql("UPDATE event_outbox SET sent_at = NOW(), last_error = NULL WHERE id = ?")
                            .param(event.id()).update();
                    continue;
                }
                if (code == Status.Code.INVALID_ARGUMENT) {
                    markRejected(event, code + " " + e.getStatus().getDescription());
                    continue;
                }
                postpone(event, e);
                return;
            } catch (HttpStatusCodeException e) {
                if (e.getStatusCode().isSameCodeAs(HttpStatus.CONFLICT)) {
                    jdbc.sql("UPDATE event_outbox SET sent_at = NOW(), last_error = NULL WHERE id = ?")
                            .param(event.id()).update();
                    continue;
                }
                if (!rejected(e)) {
                    postpone(event, e);
                    return;
                }
                markRejected(event, e.getStatusCode().value() + " " + e.getResponseBodyAsString());
            } catch (RuntimeException e) {
                postpone(event, e);
                return;
            }
        }
    }

    private void markRejected(Pending event, String reason) {
        jdbc.sql("UPDATE event_outbox SET attempts = attempts + 1, rejected_at = NOW(), last_error = ? WHERE id = ?")
                .params(truncate(reason), event.id())
                .update();
        log.atError()
                .addKeyValue("eventId", event.id())
                .addKeyValue("eventType", event.type())
                .addKeyValue("reason", reason)
                .log("Ядро отклонило событие");
    }

    private static boolean rejected(HttpStatusCodeException e) {
        return e.getStatusCode().isSameCodeAs(HttpStatus.BAD_REQUEST)
                || e.getStatusCode().isSameCodeAs(HttpStatus.UNPROCESSABLE_ENTITY);
    }

    private void postpone(Pending event, RuntimeException e) {
        Duration backoff = backoff(event.attempts() + 1);
        jdbc.sql("""
                        UPDATE event_outbox
                        SET attempts = attempts + 1, last_error = ?,
                            next_attempt_at = NOW() + MAKE_INTERVAL(secs => ?)
                        WHERE id = ?""")
                .params(truncate(e.getMessage()), backoff.toSeconds(), event.id())
                .update();
        log.atWarn()
                .addKeyValue("eventId", event.id())
                .addKeyValue("eventType", event.type())
                .addKeyValue("attempt", event.attempts() + 1)
                .log("Не удалось доставить событие в ядро, повторим позже");
    }

    private void send(Pending event, String token) {
        String key = serviceName + "-" + event.id();
        if (!coreGrpc.isEmpty()) {
            grpcClient.deliver(coreGrpc, event.id(), event.type(), event.payload(), key, token);
            return;
        }
        String body = "{\"id\":" + event.id() + ",\"type\":\"" + event.type() + "\",\"payload\":" + event.payload() + "}";
        restClient.post()
                .uri(coreUrl.resolve("/api/events"))
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .header("Idempotency-Key", key)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toBodilessEntity();
    }

    private String token() {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .id(UUID.randomUUID().toString())
                .issuer(security.jwtIssuer())
                .issuedAt(now)
                .expiresAt(now.plus(TOKEN_TTL))
                .subject(serviceName)
                .claim(JwtConfig.ROLE_CLAIM, Roles.SERVICE)
                .claim(JwtConfig.NAME_CLAIM, serviceName)
                .build();
        return jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(JwtConfig.ALGORITHM).build(), claims))
                .getTokenValue();
    }

    private static Duration backoff(int attempts) {
        Duration delay = Duration.ofSeconds(10).multipliedBy(1L << Math.min(attempts - 1, 20));
        return delay.compareTo(MAX_BACKOFF) > 0 ? MAX_BACKOFF : delay;
    }

    private static String truncate(String message) {
        if (message == null) {
            return "unknown";
        }
        return message.length() > 500 ? message.substring(0, 500) : message;
    }

    private record Pending(long id, String type, String payload, int attempts) {
    }
}
