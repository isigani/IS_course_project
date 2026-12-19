package ru.itmo.sharely.core.integration;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import ru.itmo.sharely.core.IntegrationTest;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class OutboxDeliveryIntegrationTest extends IntegrationTest {

    private static final FakeService SERVICE = new FakeService();

    @DynamicPropertySource
    static void services(DynamicPropertyRegistry registry) {
        registry.add("sharely.integration.payment-url", SERVICE::url);
        registry.add("sharely.integration.rating-url", SERVICE::url);
        registry.add("sharely.integration.notify-url", SERVICE::url);
        registry.add("resilience4j.timelimiter.configs.default.timeout-duration", () -> "300ms");
        registry.add("resilience4j.retry.configs.default.wait-duration", () -> "10ms");
        registry.add("resilience4j.circuitbreaker.configs.default.wait-duration-in-open-state", () -> "1h");
    }

    @Autowired
    private OutboxDispatcher dispatcher;

    @Autowired
    private CircuitBreakerRegistry circuitBreakers;

    @BeforeEach
    void reset() {
        jdbc.update("UPDATE outbox_event SET status = 'SENT', sent_at = NOW() WHERE status = 'NEW'");
        circuitBreakers.getAllCircuitBreakers().forEach(CircuitBreaker::reset);
        SERVICE.respond(202, 0);
    }

    @Test
    void deliversEventWithServiceTokenAndIdempotencyKey() throws Exception {
        long id = newEvent("NOTIFY");
        dispatcher.dispatch();

        assertThat(status(id)).containsEntry("status", "SENT").containsEntry("attempts", 1);
        assertThat(SERVICE.requests()).hasSize(1);
        FakeService.Request request = SERVICE.requests().get(0);
        assertThat(request.idempotencyKey()).isEqualTo("outbox-" + id);
        assertThat(json.readTree(request.body()).get("type").asText()).isEqualTo("TEST_EVENT");

        JsonNode claims = json.readTree(Base64.getUrlDecoder()
                .decode(request.authorization().substring("Bearer ".length()).split("\\.")[1]));
        assertThat(claims.get("role").asText()).isEqualTo("SERVICE");
    }

    @Test
    void serverErrorsAreRetriedAndEventIsPostponed() {
        SERVICE.respond(503, 0);
        long id = newEvent("PAYMENT");
        dispatcher.dispatch();

        assertThat(SERVICE.requestsFor(id)).isEqualTo(3);
        Map<String, Object> row = status(id);
        assertThat(row).containsEntry("status", "NEW").containsEntry("attempts", 1);
        assertThat(((Timestamp) row.get("next_attempt_at")).toInstant()).isAfter(Instant.now());
    }

    @Test
    void timeoutIsTreatedAsFailure() {
        SERVICE.respond(202, 1000);
        long id = newEvent("RATING");
        dispatcher.dispatch();

        assertThat(status(id)).containsEntry("status", "NEW").containsEntry("attempts", 1);
    }

    @Test
    void rejectedEventIsNotRetried() {
        SERVICE.respond(422, 0);
        long id = newEvent("NOTIFY");
        dispatcher.dispatch();

        assertThat(SERVICE.requestsFor(id)).isEqualTo(1);
        assertThat(status(id)).containsEntry("status", "FAILED").containsEntry("attempts", 1);
    }

    @Test
    void authErrorIsTreatedAsMisconfigurationAndRetriedLater() {
        SERVICE.respond(401, 0);
        long id = newEvent("RATING");
        dispatcher.dispatch();

        Map<String, Object> row = status(id);
        assertThat(row).containsEntry("status", "NEW").containsEntry("attempts", 1);
        assertThat(((Timestamp) row.get("next_attempt_at")).toInstant()).isAfter(Instant.now());
    }

    @Test
    void alreadyProcessedEventCountsAsDelivered() {
        SERVICE.respond(409, 0);
        long id = newEvent("PAYMENT");
        dispatcher.dispatch();

        assertThat(status(id)).containsEntry("status", "SENT");
    }

    @Test
    void circuitBreakerOpensAndStopsCallingService() {
        SERVICE.respond(503, 0);
        newEvent("NOTIFY");
        newEvent("NOTIFY");
        long third = newEvent("NOTIFY");
        long otherTarget = newEvent("RATING");

        dispatcher.dispatch();

        assertThat(circuitBreakers.circuitBreaker("notify").getState()).isEqualTo(CircuitBreaker.State.OPEN);
        long notifyCalls = SERVICE.requests().size() - SERVICE.requestsFor(otherTarget);
        assertThat(notifyCalls).isEqualTo(5);
        assertThat(status(third)).containsEntry("status", "NEW").containsEntry("attempts", 0);
        assertThat(SERVICE.requestsFor(otherTarget)).isEqualTo(3);

        SERVICE.respond(202, 0);
        dispatcher.dispatch();
        assertThat(SERVICE.requestsFor(third)).isZero();
        assertThat(status(third)).containsEntry("status", "NEW");
    }

    private long newEvent(String target) {
        return jdbc.queryForObject("""
                INSERT INTO outbox_event (target, event_type, payload)
                VALUES (?, 'TEST_EVENT', '{"user_id": 8, "title": "t", "body": "b"}')
                RETURNING id
                """, Long.class, target);
    }

    private Map<String, Object> status(long id) {
        return jdbc.queryForMap(
                "SELECT status, attempts, next_attempt_at FROM outbox_event WHERE id = ?", id);
    }
}
