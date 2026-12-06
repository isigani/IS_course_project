package ru.itmo.sharely.core.security;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import ru.itmo.sharely.core.IntegrationTest;
import ru.itmo.sharely.core.service.auth.LoginAttemptService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SecurityIntegrationTest extends IntegrationTest {

    @Test
    void loginReturnsTokenAndMeReturnsUser() throws Exception {
        String token = login("admin@sharely.ru", SEED_PASSWORD);

        mvc.perform(get("/api/auth/me").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("admin@sharely.ru"))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void loginIsCaseInsensitiveByEmail() throws Exception {
        login("Manager@Sharely.RU", SEED_PASSWORD);
    }

    @Test
    void wrongPasswordIsRejectedAndRepeatedFailuresAreLimited() throws Exception {
        for (int i = 0; i < LoginAttemptService.MAX_FAILURES; i++) {
            loginRequest("petrova@sharely.ru", "wrong-password").andExpect(status().isUnauthorized());
        }
        loginRequest("petrova@sharely.ru", SEED_PASSWORD).andExpect(status().isTooManyRequests());
    }

    @Test
    void unknownEmailGetsSameAnswerAsWrongPassword() throws Exception {
        loginRequest("nobody@sharely.ru", SEED_PASSWORD)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Неверная почта или пароль"));
    }

    @Test
    void requestWithoutTokenIsUnauthorized() throws Exception {
        mvc.perform(get("/api/rentals")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void forgedTokenIsRejected() throws Exception {
        String token = login("ivanov@sharely.ru", SEED_PASSWORD);
        String[] parts = token.split("\\.");
        String forged = parts[0] + "." + parts[1] + "." + "A".repeat(parts[2].length());
        mvc.perform(get("/api/rentals").header("Authorization", bearer(forged)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void catalogIsPublic() throws Exception {
        mvc.perform(get("/api/models")).andExpect(status().isOk());
        mvc.perform(get("/api/categories")).andExpect(status().isOk());
    }

    @Test
    void rolesRestrictAccess() throws Exception {
        String client = login("artem.k@mail.ru", SEED_PASSWORD);
        String employee = login("sidorov@sharely.ru", SEED_PASSWORD);
        String manager = login("manager@sharely.ru", SEED_PASSWORD);

        mvc.perform(get("/api/rentals").header("Authorization", bearer(client)))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/rentals").header("Authorization", bearer(employee)))
                .andExpect(status().isOk());
        mvc.perform(get("/api/users").header("Authorization", bearer(manager)))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/categories/1").header("Authorization", bearer(manager)))
                .andExpect(status().isForbidden());
    }

    @Test
    void registerCreatesClientWithProfile() throws Exception {
        String body = """
                {"fullName": "Тестов Тест Тестович", "email": "New.Client@Example.com",
                 "phone": "+79990000001", "password": "password123",
                 "birthDate": "2000-01-01", "pdConsent": true}""";
        String response = mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.role").value("CLIENT"))
                .andExpect(jsonPath("$.user.email").value("new.client@example.com"))
                .andReturn().getResponse().getContentAsString();
        long userId = json.readTree(response).at("/user/id").asLong();

        Integer profiles = jdbc.queryForObject(
                "SELECT COUNT(*) FROM sharely_core.client_profile WHERE user_id = ?", Integer.class, userId);
        assertThat(profiles).isEqualTo(1);
        String hash = jdbc.queryForObject(
                "SELECT password_hash FROM sharely_core.app_user WHERE id = ?", String.class, userId);
        assertThat(hash).startsWith("$2a$").doesNotContain("password123");

        login("new.client@example.com", "password123");

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void registerRejectsMinorsAndMissingConsent() throws Exception {
        String minor = """
                {"fullName": "Юный Клиент", "email": "young@example.com", "phone": "+79990000002",
                 "password": "password123", "birthDate": "2015-01-01", "pdConsent": true}""";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(minor))
                .andExpect(status().isConflict());

        String noConsent = """
                {"fullName": "Без Согласия", "email": "noconsent@example.com", "phone": "+79990000003",
                 "password": "password123", "birthDate": "2000-01-01", "pdConsent": false}""";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(noConsent))
                .andExpect(status().isBadRequest());
    }

    @Test
    void blockedUserLosesAccessImmediately() throws Exception {
        String token = login("nikita.popov@mail.ru", SEED_PASSWORD);
        mvc.perform(get("/api/auth/me").header("Authorization", bearer(token))).andExpect(status().isOk());

        jdbc.update("UPDATE sharely_core.app_user SET blocked = TRUE WHERE email = 'nikita.popov@mail.ru'");
        try {
            mvc.perform(get("/api/auth/me").header("Authorization", bearer(token)))
                    .andExpect(status().isUnauthorized());
            loginRequest("nikita.popov@mail.ru", SEED_PASSWORD).andExpect(status().isForbidden());
        } finally {
            jdbc.update("UPDATE sharely_core.app_user SET blocked = FALSE WHERE email = 'nikita.popov@mail.ru'");
        }
    }
}
