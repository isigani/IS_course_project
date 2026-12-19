package ru.itmo.sharely.common.security;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(name = "sharely.security.remote-user-state", havingValue = "true")
public class UserStateRepository {

    private final JdbcClient jdbc;

    public void save(long userId, String role, boolean blocked) {
        jdbc.sql("""
                        INSERT INTO user_state (user_id, role, blocked) VALUES (?, ?, ?)
                        ON CONFLICT (user_id) DO UPDATE
                        SET role = EXCLUDED.role, blocked = EXCLUDED.blocked, updated_at = NOW()""")
                .params(userId, role, blocked)
                .update();
    }

    public Optional<State> find(long userId) {
        return jdbc.sql("SELECT role, blocked FROM user_state WHERE user_id = ?")
                .param(userId)
                .query((rs, row) -> new State(rs.getString("role"), rs.getBoolean("blocked")))
                .optional();
    }

    public record State(String role, boolean blocked) {
    }
}
