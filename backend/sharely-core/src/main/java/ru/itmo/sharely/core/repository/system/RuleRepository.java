package ru.itmo.sharely.core.repository.system;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Objects;

@Repository
@RequiredArgsConstructor
public class RuleRepository {

    private final JdbcClient jdbc;

    public BigDecimal number(String key) {
        return jdbc.sql("SELECT get_setting_num(?)")
                .param(key)
                .query(BigDecimal.class)
                .list().stream()
                .filter(Objects::nonNull)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Не задана настройка " + key));
    }

    public int integer(String key) {
        return number(key).intValue();
    }
}
