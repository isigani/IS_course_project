package ru.itmo.sharely.common.test;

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
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public final class EmbeddedDatabase {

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
            applyScripts(postgres.getPostgresDatabase(), findDbDir());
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

    private static void applyScripts(DataSource dataSource, Path dbDir) {
        List<Path> scripts;
        try (Stream<Path> files = Files.list(dbDir)) {
            scripts = files
                    .filter(p -> p.getFileName().toString().matches("V\\d+__.*\\.sql"))
                    .sorted(Comparator.comparing(p -> p.getFileName().toString()))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            for (Path script : scripts) {
                statement.execute(Files.readString(script, StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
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
