package ru.itmo.sharely.rating;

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
class RatingIntegrationTest {

    private static final long MANAGER = 2;
    private static final long EMPLOYEE = 3;
    private static final AtomicLong EVENT_IDS = new AtomicLong(2_000_000);

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        EmbeddedDatabase.registerService(registry, "rating");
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
    void onTimeRuleUsesSettingAndIsAppliedOnce() throws Exception {
        long client = clientOfRental(101);
        setRating(client, 50);

        ratingEvent(101, "ON_TIME", null).andExpect(status().isAccepted());
        ratingEvent(101, "ON_TIME", null).andExpect(status().isAccepted());

        assertThat(rating(client)).isEqualTo(53);
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*) FROM rating_event WHERE rental_id = 101 AND event_type = 'ON_TIME'""",
                Long.class)).isEqualTo(1);
    }

    @Test
    void overduePenaltyIsCappedAndMovesClientToLowerLevel() throws Exception {
        long client = clientOfRental(102);
        setRating(client, 45);

        ratingEvent(102, "OVERDUE", 10).andExpect(status().isAccepted());

        assertThat(rating(client)).isEqualTo(25);
        assertThat(level(client)).isEqualTo("LIMITED");
        Map<String, Object> event = jdbc.queryForMap("""
                SELECT delta::int AS delta, rating_after::int AS rating_after FROM rating_event
                WHERE rental_id = 102 AND event_type = 'OVERDUE'""");
        assertThat(event).containsEntry("delta", -20).containsEntry("rating_after", 25);
    }

    @Test
    void damageRuleRecalculatesTrustLevelByTrigger() throws Exception {
        long client = clientOfRental(103);
        setRating(client, 62);
        assertThat(level(client)).isEqualTo("RELIABLE");

        ratingEvent(103, "MINOR_DAMAGE", null).andExpect(status().isAccepted());

        assertThat(rating(client)).isEqualTo(52);
        assertThat(level(client)).isEqualTo("BASIC");
    }

    @Test
    void invalidRatingEventsAreRejected() throws Exception {
        ratingEvent(101, "MANUAL", null).andExpect(status().isUnprocessableEntity());
        ratingEvent(101, "PRAISE", null).andExpect(status().isUnprocessableEntity());
        ratingEvent(999_999, "ON_TIME", null).andExpect(status().isUnprocessableEntity());
        ratingEvent(102, "OVERDUE", 0).andExpect(status().isUnprocessableEntity());
        sendEvent(Map.of("rental_id", 101)).andExpect(status().isUnprocessableEntity());
    }

    @Test
    void managerAdjustsRatingWithCommentAndRatingIsClamped() throws Exception {
        setRating(5, 97);
        String manager = token(MANAGER, Roles.MANAGER);

        adjust(5, manager, 10, "Бонус за долгое сотрудничество")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.eventType").value("MANUAL"))
                .andExpect(jsonPath("$.ratingAfter").value(100));
        assertThat(level(5)).isEqualTo("PREMIUM");

        adjust(5, manager, -5, " ").andExpect(status().isBadRequest());
        adjust(5, token(EMPLOYEE, Roles.EMPLOYEE), 5, "без прав").andExpect(status().isForbidden());
        adjust(5, token(12, Roles.CLIENT), 5, "сам себе").andExpect(status().isForbidden());
        adjust(999_999, manager, 5, "нет клиента").andExpect(status().isNotFound());
    }

    @Test
    void clientSeesOwnLevelConditionsAndHistory() throws Exception {
        long user = 8;
        long client = jdbc.queryForObject("SELECT client_id FROM client_rating WHERE user_id = ?", Long.class, user);
        setRating(client, 70);
        String token = token(user, Roles.CLIENT);

        perform(get("/api/rating/me"), token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clientId").value(client))
                .andExpect(jsonPath("$.rating").value(70))
                .andExpect(jsonPath("$.level.code").value("RELIABLE"))
                .andExpect(jsonPath("$.level.maxDays").value(14))
                .andExpect(jsonPath("$.nextLevel.code").value("PREMIUM"))
                .andExpect(jsonPath("$.pointsToNextLevel").value(15));

        JsonNode history = body(perform(get("/api/rating/me/history").param("size", "100"), token)
                .andExpect(status().isOk()));
        assertThat(history.get("content")).isNotEmpty()
                .allSatisfy(e -> assertThat(e.get("clientId").asLong()).isEqualTo(client));

        perform(get("/api/rating/clients/" + client), token).andExpect(status().isForbidden());
        perform(get("/api/rating/clients/" + client + "/history"), token(EMPLOYEE, Roles.EMPLOYEE))
                .andExpect(status().isOk());
    }

    @Test
    void clientLeavesReviewOnlyForOwnClosedRentalOnce() throws Exception {
        String owner = token(10, Roles.CLIENT);

        review(7, owner, 5).andExpect(status().isCreated()).andExpect(jsonPath("$.hidden").value(false));
        review(7, owner, 4).andExpect(status().isConflict());
        review(103, owner, 5)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("после завершения аренды")));
        review(5, owner, 5).andExpect(status().isNotFound());
        review(5, token(MANAGER, Roles.MANAGER), 5).andExpect(status().isForbidden());
    }

    @Test
    void managerHidesReviewAndClientCanWriteNewOne() throws Exception {
        String owner = token(9, Roles.CLIENT);
        long reviewId = body(review(5, owner, 1).andExpect(status().isCreated())).get("id").asLong();

        perform(post("/api/rating/reviews/" + reviewId + "/hide"), owner).andExpect(status().isForbidden());
        perform(post("/api/rating/reviews/" + reviewId + "/hide"), token(MANAGER, Roles.MANAGER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hidden").value(true));
        review(5, owner, 4).andExpect(status().isCreated());
    }

    private ResultActions ratingEvent(long rentalId, String type, Integer days) throws Exception {
        Map<String, Object> payload = days == null
                ? Map.of("rental_id", rentalId, "event_type", type)
                : Map.of("rental_id", rentalId, "event_type", type, "days", days);
        return sendEvent(payload);
    }

    private ResultActions sendEvent(Map<String, Object> payload) throws Exception {
        String body = json.writeValueAsString(Map.of("id", EVENT_IDS.incrementAndGet(), "type", "RATING_CHANGE",
                "payload", payload));
        return perform(post("/api/events").contentType(MediaType.APPLICATION_JSON).content(body),
                token(0, Roles.SERVICE));
    }

    private ResultActions adjust(long clientId, String token, int delta, String comment) throws Exception {
        return perform(post("/api/rating/clients/" + clientId + "/adjust")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("delta", delta, "comment", comment))), token);
    }

    private ResultActions review(long rentalId, String token, int score) throws Exception {
        return perform(post("/api/rating/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("rentalId", rentalId, "score", score, "text", "Отзыв"))),
                token);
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

    private long clientOfRental(long rentalId) {
        return jdbc.queryForObject("SELECT client_id FROM rental_client WHERE rental_id = ?", Long.class, rentalId);
    }

    private void setRating(long clientId, int rating) {
        jdbc.update("UPDATE client_rating SET rating = ? WHERE client_id = ?", rating, clientId);
    }

    private int rating(long clientId) {
        return jdbc.queryForObject("SELECT rating FROM client_rating WHERE client_id = ?", Integer.class, clientId);
    }

    private String level(long clientId) {
        return jdbc.queryForObject("""
                SELECT tl.code FROM client_rating cr
                JOIN trust_level tl ON cr.rating BETWEEN tl.min_rating AND tl.max_rating
                WHERE cr.client_id = ?""",
                String.class, clientId);
    }
}
