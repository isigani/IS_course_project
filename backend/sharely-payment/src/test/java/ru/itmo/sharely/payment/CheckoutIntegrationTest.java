package ru.itmo.sharely.payment;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import ru.itmo.sharely.common.security.Roles;
import ru.itmo.sharely.common.security.SecurityProperties;
import ru.itmo.sharely.common.test.EmbeddedDatabase;
import ru.itmo.sharely.common.test.TestTokens;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CheckoutIntegrationTest {

    private static final long AWAITING_RENTAL = 105;
    private static final long AWAITING_RENTAL_OWNER = 13;
    private static final long PAID_RENTAL = 104;
    private static final long OTHER_CLIENT = 8;
    private static final long MANAGER = 2;
    private static final AtomicLong EVENT_IDS = new AtomicLong(1_000_000);

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        EmbeddedDatabase.registerService(registry, "payment");
    }

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private JwtEncoder encoder;

    @Autowired
    private SecurityProperties security;

    @Test
    void gatewayInfoIsPublicAndShowsEmulatorWithoutKey() throws Exception {
        mvc.perform(get("/api/payments/gateway"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mode").value("emulator"))
                .andExpect(jsonPath("$.currency").value("rub"));
    }

    @Test
    void clientPaysSeedPaymentWithTestCard() throws Exception {
        long paymentId = jdbc.queryForObject(
                "SELECT id FROM payment WHERE idempotency_key = 'rent-105'", Long.class);
        String client = token(AWAITING_RENTAL_OWNER, Roles.CLIENT);

        JsonNode checkout = body(perform(post("/api/payments/" + paymentId + "/checkout"), client)
                .andExpect(status().isOk()));
        assertThat(checkout.get("clientSecret").asText()).contains("_secret_");
        assertThat(checkout.get("stripePaymentId").asText()).startsWith("pi_");
        assertThat(checkout.get("amount").decimalValue()).isPositive();

        confirm(paymentId, client, "pm_card_chargeDeclined")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FAILED"));
        confirm(paymentId, client, "pm_card_visa")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCEEDED"))
                .andExpect(jsonPath("$.cardLast4").value("4242"));

        perform(post("/api/payments/" + paymentId + "/checkout"), client).andExpect(status().isConflict());
        perform(post("/api/payments/" + paymentId + "/sync"), client)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCEEDED"));
    }

    @Test
    void foreignPaymentIsHidden() throws Exception {
        long paymentId = createPayment(AWAITING_RENTAL, 1500);
        String stranger = token(OTHER_CLIENT, Roles.CLIENT);

        perform(post("/api/payments/" + paymentId + "/checkout"), stranger).andExpect(status().isNotFound());
        confirm(paymentId, stranger, "pm_card_visa").andExpect(status().isNotFound());
        JsonNode mine = body(perform(get("/api/payments/my").param("size", "100"), stranger)
                .andExpect(status().isOk()));
        mine.get("content").forEach(p -> assertThat(p.get("id").asLong()).isNotEqualTo(paymentId));
    }

    @Test
    void clientSeesOnlyOwnPayments() throws Exception {
        long paymentId = createPayment(AWAITING_RENTAL, 990);
        JsonNode mine = body(perform(get("/api/payments/my").param("size", "100"),
                token(AWAITING_RENTAL_OWNER, Roles.CLIENT)).andExpect(status().isOk()));

        List<Long> ownRentals = jdbc.queryForList(
                "SELECT rental_id FROM rental_owner WHERE user_id = ?", Long.class, AWAITING_RENTAL_OWNER);
        assertThat(mine.get("content")).allSatisfy(p -> assertThat(ownRentals).contains(p.get("rentalId").asLong()));
        assertThat(mine.get("content").findValuesAsText("id")).contains(String.valueOf(paymentId));
    }

    @Test
    void createPaymentEventIsIdempotent() throws Exception {
        long eventId = EVENT_IDS.incrementAndGet();
        Map<String, Object> payload = Map.of("rental_id", AWAITING_RENTAL, "amount", 7800);
        sendEvent(eventId, "CREATE_PAYMENT", payload).andExpect(status().isAccepted());
        sendEvent(eventId, "CREATE_PAYMENT", payload).andExpect(status().isAccepted());

        Map<String, Object> row = jdbc.queryForMap("""
                SELECT COUNT(*) AS cnt, MAX(status) AS status, MAX(type) AS type, MAX(stripe_payment_id) AS stripe
                FROM payment WHERE idempotency_key = ?""", "outbox-" + eventId);
        assertThat(row).containsEntry("cnt", 1L).containsEntry("status", "PENDING").containsEntry("type", "RENT");
        assertThat((String) row.get("stripe")).startsWith("pi_emul_");
    }

    @Test
    void invalidEventsAreRejected() throws Exception {
        sendEvent(EVENT_IDS.incrementAndGet(), "CREATE_PAYMENT", Map.of("rental_id", AWAITING_RENTAL))
                .andExpect(status().isUnprocessableEntity());
        sendEvent(EVENT_IDS.incrementAndGet(), "CREATE_PAYMENT",
                Map.of("rental_id", AWAITING_RENTAL, "amount", 100, "type", "GIFT"))
                .andExpect(status().isUnprocessableEntity());
        sendEvent(EVENT_IDS.incrementAndGet(), "CREATE_PAYMENT", Map.of("rental_id", 999_999, "amount", 100))
                .andExpect(status().isUnprocessableEntity());
        sendEvent(EVENT_IDS.incrementAndGet(), "REFUND_PAYMENT", Map.of("rental_id", PAID_RENTAL, "amount", 10_000_000))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void refundEventReturnsMoneyForRentPayment() throws Exception {
        long eventId = EVENT_IDS.incrementAndGet();
        sendEvent(eventId, "REFUND_PAYMENT", Map.of("rental_id", PAID_RENTAL, "amount", 100))
                .andExpect(status().isAccepted());

        Map<String, Object> refund = jdbc.queryForMap("""
                SELECT r.type, r.status, r.refund_of_id, o.idempotency_key AS original
                FROM payment r JOIN payment o ON o.id = r.refund_of_id
                WHERE r.idempotency_key = ?""", "outbox-" + eventId);
        assertThat(refund).containsEntry("type", "REFUND").containsEntry("status", "SUCCEEDED")
                .containsEntry("original", "rent-" + PAID_RENTAL);
    }

    @Test
    void refundEventCanTargetBuyoutPayment() throws Exception {
        long eventId = EVENT_IDS.incrementAndGet();
        sendEvent(eventId, "REFUND_PAYMENT", Map.of("rental_id", 107, "amount", 100, "of_type", "BUYOUT"))
                .andExpect(status().isAccepted());
        assertThat(jdbc.queryForObject("""
                SELECT o.idempotency_key FROM payment r
                JOIN payment o ON o.id = r.refund_of_id WHERE r.idempotency_key = ?""",
                String.class, "outbox-" + eventId)).isEqualTo("buyout-107");
        sendEvent(EVENT_IDS.incrementAndGet(), "REFUND_PAYMENT", Map.of("rental_id", 105, "amount", 1, "of_type",
                "EXTENSION")).andExpect(status().isUnprocessableEntity());
    }

    @Test
    void managerRefundIsCheckedByDatabaseTrigger() throws Exception {
        long paymentId = createPayment(AWAITING_RENTAL, 2000);
        String client = token(AWAITING_RENTAL_OWNER, Roles.CLIENT);
        String manager = token(MANAGER, Roles.MANAGER);

        refund(paymentId, client, "r-client", 100).andExpect(status().isForbidden());
        refund(paymentId, manager, "r-early", 100).andExpect(status().isUnprocessableEntity());

        confirm(paymentId, client, "pm_card_visa").andExpect(status().isOk());
        refund(paymentId, manager, "r-" + paymentId + "-1", 1500)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("REFUND"))
                .andExpect(jsonPath("$.status").value("SUCCEEDED"))
                .andExpect(jsonPath("$.refundOfId").value(paymentId));
        refund(paymentId, manager, "r-" + paymentId + "-1", 1500).andExpect(status().isCreated());
        refund(paymentId, manager, "r-" + paymentId + "-2", 600)
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value(containsString("больше исходного платежа")));
    }

    @Test
    void blockedUserIsRejectedRightAfterUserStateEvent() throws Exception {
        String client = token(AWAITING_RENTAL_OWNER, Roles.CLIENT);
        perform(get("/api/payments/my"), client).andExpect(status().isOk());

        sendEvent(EVENT_IDS.incrementAndGet(), "USER_STATE",
                Map.of("user_id", AWAITING_RENTAL_OWNER, "role", "CLIENT", "blocked", true))
                .andExpect(status().isAccepted());
        try {
            perform(get("/api/payments/my"), client).andExpect(status().isUnauthorized());
        } finally {
            sendEvent(EVENT_IDS.incrementAndGet(), "USER_STATE",
                    Map.of("user_id", AWAITING_RENTAL_OWNER, "role", "CLIENT", "blocked", false))
                    .andExpect(status().isAccepted());
        }
        perform(get("/api/payments/my"), client).andExpect(status().isOk());
    }

    @Test
    void cancelByKeyTouchesOnlyThatPayment() throws Exception {
        long first = createPayment(AWAITING_RENTAL, 111);
        long second = createPayment(AWAITING_RENTAL, 222);
        String key = jdbc.queryForObject("SELECT idempotency_key FROM payment WHERE id = ?", String.class, first);

        sendEvent(EVENT_IDS.incrementAndGet(), "CANCEL_PAYMENT",
                Map.of("rental_id", AWAITING_RENTAL, "type", "RENT", "idempotency_key", key))
                .andExpect(status().isAccepted());

        assertThat(jdbc.queryForObject("SELECT status FROM payment WHERE id = ?", String.class, first))
                .isEqualTo("FAILED");
        assertThat(jdbc.queryForObject("SELECT status FROM payment WHERE id = ?", String.class, second))
                .isEqualTo("PENDING");
    }

    @Test
    void webhookIsDisabledWithoutSecret() throws Exception {
        mvc.perform(post("/api/payments/stripe/webhook")
                        .header("Stripe-Signature", "t=1,v1=x")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void unknownTestCardIsRejected() throws Exception {
        long paymentId = createPayment(AWAITING_RENTAL, 300);
        String client = token(AWAITING_RENTAL_OWNER, Roles.CLIENT);
        confirm(paymentId, client, "4242424242424242").andExpect(status().isBadRequest());
        confirm(paymentId, client, "pm_card_unknown").andExpect(status().isBadRequest());
    }

    private long createPayment(long rentalId, int amount) throws Exception {
        long eventId = EVENT_IDS.incrementAndGet();
        sendEvent(eventId, "CREATE_PAYMENT", Map.of("rental_id", rentalId, "amount", amount))
                .andExpect(status().isAccepted());
        return jdbc.queryForObject("SELECT id FROM payment WHERE idempotency_key = ?",
                Long.class, "outbox-" + eventId);
    }

    private ResultActions sendEvent(long id, String type, Map<String, Object> payload) throws Exception {
        String body = json.writeValueAsString(Map.of("id", id, "type", type, "payload", payload));
        return perform(post("/api/events").contentType(MediaType.APPLICATION_JSON).content(body),
                token(0, Roles.SERVICE));
    }

    private ResultActions confirm(long paymentId, String token, String method) throws Exception {
        return perform(post("/api/payments/" + paymentId + "/test-confirm")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("paymentMethod", method))), token);
    }

    private ResultActions refund(long paymentId, String token, String key, int amount) throws Exception {
        return perform(post("/api/payments/" + paymentId + "/refund")
                .header("Idempotency-Key", key)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("amount", amount))), token);
    }

    private ResultActions perform(MockHttpServletRequestBuilder request, String token) throws Exception {
        return mvc.perform(request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
    }

    private JsonNode body(ResultActions result) throws Exception {
        return json.readTree(result.andReturn().getResponse().getContentAsString());
    }

    private String token(long userId, String role) {
        return TestTokens.issue(encoder, security, userId, role);
    }
}
