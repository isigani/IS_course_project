package ru.itmo.sharely.core.service.user;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import ru.itmo.sharely.common.test.EmbeddedDatabase;
import ru.itmo.sharely.core.IntegrationTest;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(OutputCaptureExtension.class)
class PassportIntegrationTest extends IntegrationTest {

    private static final String CLIENT = "alina.v@yandex.ru";
    private static final long CLIENT_ID = 8;
    private static final String PENDING_CLIENT = "nikita.popov@mail.ru";
    private static final String EMPLOYEE_POINT_2 = "ivanov@sharely.ru";
    private static final String EMPLOYEE_POINT_3 = "sidorov@sharely.ru";
    private static final String NUMBER = "731846";
    private static final String MANAGER = "manager@sharely.ru";
    private static final String ADMIN = "admin@sharely.ru";

    private final LocalDate today = LocalDate.now();

    @BeforeEach
    @AfterEach
    void reset() {
        jdbc.update("""
                UPDATE sharely_core.rental SET status = 'CANCELLED'
                WHERE client_id = ? AND id > 107 AND status IN ('AWAITING_PAYMENT', 'CONFIRMED')""", CLIENT_ID);
        jdbc.update("""
                UPDATE sharely_core.client_profile
                SET verification = 'NONE', passport_encrypted = NULL, passport_hash = NULL, birth_date = '2000-04-25'
                WHERE id = ?""", CLIENT_ID);
    }

    @Test
    void schemaIsCreatedByFlywayMigrations() {
        assertThat(jdbc.queryForList("SELECT version FROM public." + EmbeddedDatabase.HISTORY_TABLE
                + " WHERE success ORDER BY installed_rank", String.class)).containsExactly("1", "2", "3", "4", "5");
    }

    @Test
    void clientSubmitsPassportThatIsStoredEncryptedAndUnique(CapturedOutput output) throws Exception {
        String client = login(CLIENT, SEED_PASSWORD);
        perform(get("/api/profile/passport"), client, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verification").value("NONE"))
                .andExpect(jsonPath("$.note").value(containsString("класса A")));

        perform(put("/api/profile/passport"), client, passport("45", NUMBER, 30)).andExpect(status().isBadRequest());
        perform(put("/api/profile/passport"), client, Map.of("series", "4519", "number", NUMBER,
                "issueDate", today.minusYears(1), "birthDate", today.minusYears(17)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("18")));
        perform(put("/api/profile/passport"), client, passport("4519", NUMBER, 30))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verification").value("PENDING"))
                .andExpect(jsonPath("$.passport").value("45** ***846"));

        Map<String, Object> stored = jdbc.queryForMap("""
                SELECT passport_encrypted, passport_hash, verification FROM sharely_core.client_profile WHERE id = ?""",
                CLIENT_ID);
        assertThat(new String((byte[]) stored.get("passport_encrypted"), StandardCharsets.ISO_8859_1))
                .doesNotContain(NUMBER);
        assertThat((String) stored.get("passport_hash")).hasSize(64).doesNotContain(NUMBER);

        perform(put("/api/profile/passport"), login(PENDING_CLIENT, SEED_PASSWORD), passport("4519", NUMBER, 30))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("другой учетной записи")));
        assertThat(appLogs(output)).doesNotContain(NUMBER);
    }

    @Test
    void staffSeesMaskedPassportAndEveryFullViewIsLogged(CapturedOutput output) throws Exception {
        perform(put("/api/profile/passport"), login(CLIENT, SEED_PASSWORD), passport("4519", NUMBER, 30))
                .andExpect(status().isOk());
        long rentalId = jdbc.queryForObject("""
                INSERT INTO sharely_core.rental (client_id, unit_id, point_id, start_date, end_date, delivery_type,
                                                 rent_amount, deposit_amount, status, pickup_code)
                VALUES (?, 6, 2, ?, ?, 'PICKUP', 450, 6000, 'CONFIRMED', '402913') RETURNING id""", Long.class,
                CLIENT_ID, today.plusDays(40), today.plusDays(40));
        long logged = accessCount(rentalId);

        String employee = login(EMPLOYEE_POINT_2, SEED_PASSWORD);
        perform(get("/api/operations/rentals/" + rentalId + "/passport"), employee, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passport").value("45** ***846"))
                .andExpect(jsonPath("$.full").value(false));
        assertThat(accessCount(rentalId)).isEqualTo(logged);

        perform(post("/api/operations/rentals/" + rentalId + "/passport/reveal"), login(EMPLOYEE_POINT_3, SEED_PASSWORD),
                null).andExpect(status().isForbidden());
        perform(post("/api/operations/rentals/" + rentalId + "/passport/reveal"), employee, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passport").value("4519 " + NUMBER))
                .andExpect(jsonPath("$.full").value(true));
        assertThat(accessCount(rentalId)).isEqualTo(logged + 1);
        assertThat(jdbc.queryForObject("SELECT viewer_id FROM sharely_core.passport_access WHERE rental_id = ?",
                Long.class, rentalId)).isEqualTo(3L);
        assertThat(appLogs(output)).contains("Полный просмотр паспорта клиента").doesNotContain(NUMBER);

        perform(get("/api/operations/rentals/" + rentalId + "/passport"), login(CLIENT, SEED_PASSWORD), null)
                .andExpect(status().isForbidden());

        perform(get("/api/management/passport-access"), login(MANAGER, SEED_PASSWORD)).andExpect(status().isForbidden());
        perform(get("/api/management/passport-access").param("clientId", String.valueOf(CLIENT_ID)),
                login(ADMIN, SEED_PASSWORD))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].rentalId").value(rentalId))
                .andExpect(jsonPath("$.content[0].viewerName").value("Иванов Игорь Андреевич"))
                .andExpect(jsonPath("$.content[0].viewerRole").value("EMPLOYEE"));
    }

    private static String appLogs(CapturedOutput output) {
        return output.getAll().lines()
                .filter(line -> line.startsWith("{\"logAt\""))
                .collect(Collectors.joining("\n"));
    }

    private long accessCount(long rentalId) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM sharely_core.passport_access WHERE rental_id = ?",
                Long.class, rentalId);
    }

    private Map<String, Object> passport(String series, String number, int age) {
        return Map.of("series", series, "number", number, "issueDate", today.minusYears(2),
                "birthDate", today.minusYears(age));
    }
}
