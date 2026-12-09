package ru.itmo.sharely.core.service.catalog;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import ru.itmo.sharely.core.IntegrationTest;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CatalogIntegrationTest extends IntegrationTest {

    private static final LocalDate TODAY = LocalDate.now();

    @Test
    void categoriesShowPublishedModelCount() throws Exception {
        JsonNode categories = getJson("/api/catalog/categories");
        assertThat(categories.size()).isGreaterThan(0);
        for (JsonNode c : categories) {
            Integer expected = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM equipment_model WHERE category_id = ? AND published",
                    Integer.class, c.get("id").asLong());
            assertThat(c.get("modelCount").asInt()).isEqualTo(expected);
        }
    }

    @Test
    void searchReturnsOnlyPublishedModelsSortedByPrice() throws Exception {
        JsonNode page = getJson("/api/catalog/models?size=100");
        Integer published = jdbc.queryForObject(
                "SELECT COUNT(*) FROM equipment_model WHERE published", Integer.class);
        assertThat(page.at("/page/totalElements").asInt()).isEqualTo(published);

        List<Double> prices = new ArrayList<>();
        page.get("content").forEach(m -> prices.add(m.get("dailyRate").asDouble()));
        assertThat(prices).isSorted();
        page.get("content").forEach(m -> assertThat(m.get("name").asText()).isNotEqualTo("Робот-мойщик окон Hobot 2S"));
    }

    @Test
    void searchFiltersByTextPrefixCategoryPriceAndClass() throws Exception {
        JsonNode byText = getJson("/api/catalog/models?text=моющий");
        assertThat(byText.get("content")).hasSize(1);
        assertThat(byText.at("/content/0/name").asText()).isEqualTo("Моющий пылесос Karcher SE 4");
        assertThat(byText.at("/content/0/photoUrl").asText()).isEqualTo("/uploads/models/1-1.jpg");

        getJson("/api/catalog/models?categoryId=1&size=100").get("content")
                .forEach(m -> assertThat(m.get("name").asText()).containsAnyOf("Karcher"));
        getJson("/api/catalog/models?maxRate=500&size=100").get("content")
                .forEach(m -> assertThat(m.get("dailyRate").asDouble()).isLessThanOrEqualTo(500));
        getJson("/api/catalog/models?costClass=c&size=100").get("content")
                .forEach(m -> assertThat(m.get("costClass").asText()).isEqualTo("C"));

        assertThat(getJson("/api/catalog/models?text=%25").get("content")).isEmpty();
    }

    @Test
    void searchValidatesDates() throws Exception {
        mvc.perform(get("/api/catalog/models").param("start", TODAY.minusDays(1).toString()))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/catalog/models")
                        .param("start", TODAY.plusDays(5).toString()).param("end", TODAY.plusDays(2).toString()))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/catalog/models")
                        .param("start", TODAY.toString()).param("end", TODAY.plusDays(200).toString()))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/catalog/models").param("costClass", "Z")).andExpect(status().isBadRequest());
    }

    @Test
    void freeUnitsRespectBookingsAndTechnicalDay() throws Exception {
        String employee = login("ivanov@sharely.ru", SEED_PASSWORD);
        LocalDate start = TODAY.plusDays(40);
        LocalDate end = TODAY.plusDays(42);

        assertThat(freeUnitIds(employee, start, end)).contains(1L);
        long rental = bookUnit1(start, end);
        try {
            assertThat(freeUnitIds(employee, start, end)).doesNotContain(1L);
            assertThat(freeUnitIds(employee, end.plusDays(1), end.plusDays(1))).doesNotContain(1L);
            assertThat(freeUnitIds(employee, start.minusDays(1), start.minusDays(1))).doesNotContain(1L);
            assertThat(freeUnitIds(employee, end.plusDays(2), end.plusDays(3))).contains(1L);

            JsonNode calendar = getJson("/api/catalog/models/1/calendar?pointId=1&from="
                    + start.minusDays(2) + "&to=" + end.plusDays(2));
            assertThat(calendar).hasSize(7);
            long before = calendar.get(0).get("freeCount").asLong();
            assertThat(calendar.get(1).get("freeCount").asLong()).isEqualTo(before - 1);
            assertThat(calendar.get(5).get("freeCount").asLong()).isEqualTo(before - 1);
            assertThat(calendar.get(6).get("freeCount").asLong()).isEqualTo(before);
        } finally {
            jdbc.update("UPDATE rental SET status = 'CANCELLED' WHERE id = ?", rental);
        }
    }

    @Test
    void freeUnitsAreForStaffOnly() throws Exception {
        String url = "/api/catalog/models/1/free-units?pointId=1&start=" + TODAY + "&end=" + TODAY.plusDays(1);
        mvc.perform(get(url)).andExpect(status().isUnauthorized());
        String client = login("dasha.moroz@yandex.ru", SEED_PASSWORD);
        mvc.perform(get(url).header("Authorization", bearer(client))).andExpect(status().isForbidden());
    }

    @Test
    void modelCardShowsDetailsAndAvailabilityByPoint() throws Exception {
        String dates = "?start=" + TODAY.plusDays(10) + "&end=" + TODAY.plusDays(12);
        JsonNode card = getJson("/api/catalog/models/1" + dates);
        assertThat(card.get("name").asText()).isEqualTo("Моющий пылесос Karcher SE 4");
        assertThat(card.at("/category/name").asText()).isEqualTo("Клининг");
        assertThat(card.get("photos")).hasSize(2);
        assertThat(card.get("buyoutAllowed").asBoolean()).isTrue();

        long sum = 0;
        for (JsonNode p : card.get("points")) {
            sum += p.get("freeCount").asLong();
        }
        assertThat(card.get("freeCount").asLong()).isEqualTo(sum);

        JsonNode search = getJson("/api/catalog/models" + dates + "&text=Моющий");
        assertThat(search.at("/content/0/freeCount").asLong()).isEqualTo(sum);
    }

    @Test
    void unpublishedModelIsHidden() throws Exception {
        mvc.perform(get("/api/catalog/models/12")).andExpect(status().isNotFound());
        mvc.perform(get("/api/catalog/models/999")).andExpect(status().isNotFound());
    }

    @Test
    void reviewsArePublic() throws Exception {
        mvc.perform(get("/api/catalog/models/1/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    private List<Long> freeUnitIds(String token, LocalDate start, LocalDate end) throws Exception {
        String response = mvc.perform(get("/api/catalog/models/1/free-units")
                        .param("pointId", "1").param("start", start.toString()).param("end", end.toString())
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        List<Long> ids = new ArrayList<>();
        json.readTree(response).forEach(u -> ids.add(u.get("id").asLong()));
        return ids;
    }

    private long bookUnit1(LocalDate start, LocalDate end) {
        return jdbc.queryForObject("""
                INSERT INTO rental (client_id, unit_id, point_id, start_date, end_date, delivery_type,
                                                 rent_amount, deposit_amount, status, pickup_code)
                SELECT c.id, 1, 1, ?, ?, 'PICKUP', 1800, 8000, 'CONFIRMED', '123456'
                FROM client_profile AS c
                JOIN app_user AS u ON u.id = c.user_id
                WHERE u.email = 'artem.k@mail.ru'
                RETURNING id
                """, Long.class, start, end);
    }

    private JsonNode getJson(String url) throws Exception {
        String response = mvc.perform(get(url))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(response);
    }
}
