package ru.itmo.sharely.common.test;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import org.flywaydb.core.Flyway;
import org.springframework.test.context.DynamicPropertyRegistry;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class EmbeddedDatabase {

    public static final String HISTORY_TABLE = "sharely_schema_history";
    public static final String PASSPORT_KEY = "c2hhcmVseS10ZXN0LXBhc3Nwb3J0LWtleS0zMi1ieXQ=";

    private static EmbeddedPostgres postgres;

    private EmbeddedDatabase() {
    }

    public static synchronized DataSource dataSource() {
        if (postgres == null) {
            try {
                postgres = EmbeddedPostgres.builder().start();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            Flyway.configure()
                    .dataSource(postgres.getPostgresDatabase())
                    .locations("filesystem:" + findDbDir())
                    .table(HISTORY_TABLE)
                    .load()
                    .migrate();
        }
        return postgres.getPostgresDatabase();
    }

    public static void register(DynamicPropertyRegistry registry) {
        dataSource();
        registry.add("spring.datasource.url", () -> postgres.getJdbcUrl("postgres", "postgres"));
        registry.add("spring.datasource.username", () -> "postgres");
        registry.add("spring.datasource.password", () -> "");
        registry.add("sharely.security.jwt-secret", () -> "test-secret-test-secret-test-secret-123");
        registry.add("sharely.passport.key", () -> PASSPORT_KEY);
    }

    private static Path findDbDir() {
        Path dir = Path.of("").toAbsolutePath();
        while (dir != null && !Files.isDirectory(dir.resolve("db"))) {
            dir = dir.getParent();
        }
        if (dir == null) {
            throw new IllegalStateException("Не найдена папка db с миграциями базы");
        }
        return dir.resolve("db");
    }
}
