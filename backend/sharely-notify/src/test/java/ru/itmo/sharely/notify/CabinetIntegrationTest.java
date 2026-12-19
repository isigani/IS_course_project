package ru.itmo.sharely.notify;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CabinetIntegrationTest {

    private static final long CLIENT = 9;
    private static final long OTHER_CLIENT = 10;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        EmbeddedDatabase.registerService(registry, "notify");
    }

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private JwtEncoder encoder;

    @Autowired
    private SecurityProperties security;

    @Test
    void clientSeesOnlyOwnCabinetNotificationsAndMarksThemRead() throws Exception {
        long cabinet = insert(CLIENT, "CABINET");
        insert(CLIENT, "CABINET");
        long email = insert(CLIENT, "EMAIL");
        long foreign = insert(OTHER_CLIENT, "CABINET");
        String client = TestTokens.issue(encoder, security, CLIENT, Roles.CLIENT);
        long unread = jdbc.queryForObject("""
                SELECT COUNT(*) FROM notification
                WHERE user_id = ? AND channel = 'CABINET' AND read_at IS NULL""", Long.class, CLIENT);

        call(get("/api/cabinet/notifications/unread"), client)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(unread));
        call(get("/api/cabinet/notifications"), client)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.id == " + cabinet + ")]").exists())
                .andExpect(jsonPath("$.content[?(@.id == " + email + ")]").doesNotExist())
                .andExpect(jsonPath("$.content[?(@.id == " + foreign + ")]").doesNotExist());

        call(post("/api/cabinet/notifications/" + foreign + "/read"), client).andExpect(status().isNotFound());
        call(post("/api/cabinet/notifications/" + cabinet + "/read"), client)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("READ"));
        call(get("/api/cabinet/notifications/unread"), client).andExpect(jsonPath("$.count").value(unread - 1));

        call(post("/api/cabinet/notifications/read-all"), client).andExpect(jsonPath("$.count").value(0));
        call(get("/api/cabinet/notifications/unread"), client).andExpect(jsonPath("$.count").value(0));
        assertThat(jdbc.queryForObject("SELECT read_at IS NULL FROM notification WHERE id = ?",
                Boolean.class, foreign)).isTrue();
        mvc.perform(get("/api/cabinet/notifications")).andExpect(status().isUnauthorized());
    }

    private long insert(long userId, String channel) {
        return jdbc.queryForObject("""
                INSERT INTO notification (user_id, channel, type, title, body)
                VALUES (?, ?, 'TEST', 'Проверка', 'Текст') RETURNING id""", Long.class, userId, channel);
    }

    private ResultActions call(MockHttpServletRequestBuilder request, String token) throws Exception {
        return mvc.perform(request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
    }
}
