package ru.itmo.sharely.core;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import org.springframework.test.context.DynamicPropertyRegistry;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class EmbeddedDatabase {

    private static final String[] SCRIPTS = {"00_drop.sql", "01_create.sql", "02_indexes.sql", "03_fill.sql"};

    private static EmbeddedPostgres postgres;

    private EmbeddedDatabase() {
    }

    public static synchronized DataSource dataSource() {
        if (postgres == null) {
            try {
                postgres = EmbeddedPostgres.builder().start();
                Path dir = findDbDir();
                try (Connection connection = postgres.getPostgresDatabase().getConnection();
                     Statement statement = connection.createStatement()) {
                    for (String script : SCRIPTS) {
                        statement.execute(Files.readString(dir.resolve(script), StandardCharsets.UTF_8));
                    }
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            } catch (SQLException e) {
                throw new IllegalStateException("Не удалось создать тестовую базу", e);
            }
        }
        return postgres.getPostgresDatabase();
    }

    public static void register(DynamicPropertyRegistry registry) {
        dataSource();
        registry.add("spring.datasource.url", () -> postgres.getJdbcUrl("postgres", "postgres"));
        registry.add("spring.datasource.username", () -> "postgres");
        registry.add("spring.datasource.password", () -> "");
        registry.add("sharely.security.jwt-secret", () -> "test-secret-test-secret-test-secret-123");
    }

    private static Path findDbDir() {
        Path dir = Path.of("").toAbsolutePath();
        while (dir != null && !Files.isDirectory(dir.resolve("db"))) {
            dir = dir.getParent();
        }
        if (dir == null) {
            throw new IllegalStateException("Не найдена папка db со скриптами базы");
        }
        return dir.resolve("db");
    }
}
