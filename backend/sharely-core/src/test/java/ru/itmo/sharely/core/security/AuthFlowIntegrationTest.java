package ru.itmo.sharely.core.security;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import ru.itmo.sharely.core.IntegrationTest;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthFlowIntegrationTest extends IntegrationTest {

    @Test
    void registrationSendsEmailCodeAndConfirmsEmail() throws Exception {
        String token = register("confirm@example.com", "+79990001001");
        long userId = userId("confirm@example.com");
        assertThat(emailVerified(userId)).isFalse();

        String code = lastEmailBody(userId, "EMAIL_CONFIRMATION").replaceAll("\\D*(\\d{6}).*", "$1");
        assertThat(code).hasSize(6);

        String wrong = code.equals("000000") ? "111111" : "000000";
        mvc.perform(post("/api/auth/email/confirm").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"code\": \"" + wrong + "\"}"))
                .andExpect(status().isBadRequest());

        mvc.perform(post("/api/auth/email/confirm").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"code\": \"" + code + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.emailVerified").value(true));
        assertThat(emailVerified(userId)).isTrue();
    }

    @Test
    void codeCannotBeResentTooOften() throws Exception {
        String token = register("resend@example.com", "+79990001002");
        mvc.perform(post("/api/auth/email/resend").header("Authorization", bearer(token)))
                .andExpect(status().isTooManyRequests());
    }

    @Test
    void emailConfirmationRequiresToken() throws Exception {
        mvc.perform(post("/api/auth/email/confirm")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"code\": \"123456\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void passwordCanBeResetByEmailLink() throws Exception {
        long userId = userId("ksu.fed@mail.ru");
        mvc.perform(post("/api/auth/password/forgot")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"email\": \"KSU.fed@mail.ru\"}"))
                .andExpect(status().isAccepted());

        Matcher link = Pattern.compile("user=(\\d+)&token=([\\w-]+)")
                .matcher(lastEmailBody(userId, "PASSWORD_RESET"));
        assertThat(link.find()).isTrue();
        assertThat(Long.parseLong(link.group(1))).isEqualTo(userId);
        String resetToken = link.group(2);

        mvc.perform(post("/api/auth/password/reset").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new Reset(userId, "bad-token", "newPassword1"))))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/auth/password/reset").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new Reset(userId, resetToken, "newPassword1"))))
                .andExpect(status().isNoContent());

        login("ksu.fed@mail.ru", "newPassword1");
        loginRequest("ksu.fed@mail.ru", SEED_PASSWORD).andExpect(status().isUnauthorized());

        mvc.perform(post("/api/auth/password/reset").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new Reset(userId, resetToken, "anotherPass1"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void forgotPasswordDoesNotRevealUnknownEmail() throws Exception {
        Integer before = jdbc.queryForObject(
                "SELECT COUNT(*) FROM outbox_event WHERE event_type = 'PASSWORD_RESET'", Integer.class);
        mvc.perform(post("/api/auth/password/forgot")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"email\": \"ghost@example.com\"}"))
                .andExpect(status().isAccepted());
        Integer after = jdbc.queryForObject(
                "SELECT COUNT(*) FROM outbox_event WHERE event_type = 'PASSWORD_RESET'", Integer.class);
        assertThat(after).isEqualTo(before);
    }

    private String register(String email, String phone) throws Exception {
        String body = """
                {"fullName": "Клиент Тестовый", "email": "%s", "phone": "%s", "password": "password123",
                 "birthDate": "1995-05-05", "pdConsent": true}""".formatted(email, phone);
        String response = mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.emailVerified").value(false))
                .andReturn().getResponse().getContentAsString();
        JsonNode node = json.readTree(response);
        return node.get("accessToken").asText();
    }

    private long userId(String email) {
        return jdbc.queryForObject("SELECT id FROM app_user WHERE email = ?", Long.class, email);
    }

    private boolean emailVerified(long userId) {
        return jdbc.queryForObject("SELECT email_verified FROM app_user WHERE id = ?",
                Boolean.class, userId);
    }

    private String lastEmailBody(long userId, String type) {
        List<String> bodies = jdbc.queryForList("""
                SELECT payload ->> 'body' FROM outbox_event
                WHERE target = 'NOTIFY' AND event_type = ? AND (payload ->> 'user_id')::BIGINT = ?
                ORDER BY id DESC LIMIT 1
                """, String.class, type, userId);
        assertThat(bodies).hasSize(1);
        return bodies.get(0);
    }

    private record Reset(Long userId, String token, String newPassword) {
    }
}
