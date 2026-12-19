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
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class EmbeddedDatabase {

    public static final String PASSPORT_KEY = "c2hhcmVseS10ZXN0LXBhc3Nwb3J0LWtleS0zMi1ieXQ=";

    private static EmbeddedPostgres postgres;
    private static final Set<String> serviceDatabases = new HashSet<>();
    private static final Pattern INCLUDE = Pattern.compile("(?m)^\\\\ir\\s+(\\S+)\\s*$");

    private static final Map<String, List<String[]>> SEED = Map.of(
            "payment", List.<String[]>of(
                    new String[]{"SELECT id, rental_id, type, amount, status, refund_of_id, stripe_payment_id, "
                            + "idempotency_key, card_last4, created_at FROM payment ORDER BY id",
                            "payment (id, rental_id, type, amount, status, refund_of_id, stripe_payment_id, "
                                    + "idempotency_key, card_last4, created_at)"},
                    new String[]{"SELECT r.id, cp.user_id FROM rental r JOIN client_profile cp ON cp.id = r.client_id",
                            "rental_owner (rental_id, user_id)"}),
            "rating", List.<String[]>of(
                    new String[]{"SELECT id, user_id, rating, booking_blocked_until FROM client_profile",
                            "client_rating (client_id, user_id, rating, booking_blocked_until)"},
                    new String[]{"SELECT id, client_id, status = 'CLOSED' FROM rental",
                            "rental_client (rental_id, client_id, closed)"},
                    new String[]{"SELECT id, client_id, rental_id, event_type, delta, rating_after, comment, created_at "
                            + "FROM rating_event ORDER BY id",
                            "rating_event (id, client_id, rental_id, event_type, delta, rating_after, comment, created_at)"},
                    new String[]{"SELECT id, rental_id, score, text, hidden, created_at FROM review ORDER BY id",
                            "review (id, rental_id, score, text, hidden, created_at)"}),
            "notify", List.<String[]>of(
                    new String[]{"SELECT id, user_id, channel, type, title, body, status, created_at, read_at "
                            + "FROM notification ORDER BY id",
                            "notification (id, user_id, channel, type, title, body, status, created_at, read_at)"}));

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
        common(registry);
    }

    private static void common(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.username", () -> "postgres");
        registry.add("spring.datasource.password", () -> "");
        registry.add("sharely.security.jwt-secret", () -> "test-secret-test-secret-test-secret-123");
        registry.add("sharely.passport.key", () -> PASSPORT_KEY);
    }

    public static void registerService(DynamicPropertyRegistry registry, String service) {
        dataSource();
        createServiceDatabase(service);
        registry.add("spring.datasource.url", () -> postgres.getJdbcUrl("postgres", service));
        common(registry);
    }

    private static synchronized void createServiceDatabase(String service) {
        if (!serviceDatabases.add(service)) {
            return;
        }
        Path dir = findDbDir().resolve("services");
        try (Connection admin = postgres.getPostgresDatabase().getConnection();
             Statement statement = admin.createStatement()) {
            statement.execute("CREATE DATABASE " + service);
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
        DataSource target = postgres.getDatabase("postgres", service);
        try (Connection connection = target.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(serviceScript(dir, service + ".sql"));
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось создать базу сервиса " + service, e);
        }
        seed(postgres.getPostgresDatabase(), target, SEED.getOrDefault(service, List.of()));
    }

    private static String serviceScript(Path dir, String file) {
        String script;
        try {
            script = Files.readString(dir.resolve(file), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        Matcher include = INCLUDE.matcher(script);
        StringBuilder result = new StringBuilder();
        while (include.find()) {
            include.appendReplacement(result, Matcher.quoteReplacement(serviceScript(dir, include.group(1))));
        }
        include.appendTail(result);
        return result.toString().lines()
                .filter(line -> !line.startsWith("\\"))
                .reduce(new StringBuilder(), (sb, line) -> sb.append(line).append('\n'), StringBuilder::append)
                .toString();
    }

    private static void seed(DataSource core, DataSource target, List<String[]> copies) {
        try (Connection from = core.getConnection(); Connection to = target.getConnection()) {
            for (String[] copy : copies) {
                try (Statement select = from.createStatement(); ResultSet rows = select.executeQuery(copy[0])) {
                    int columns = rows.getMetaData().getColumnCount();
                    String insert = "INSERT INTO " + copy[1] + " VALUES (" + "?, ".repeat(columns - 1) + "?)";
                    try (PreparedStatement statement = to.prepareStatement(insert)) {
                        while (rows.next()) {
                            for (int i = 1; i <= columns; i++) {
                                statement.setObject(i, rows.getObject(i));
                            }
                            statement.addBatch();
                        }
                        statement.executeBatch();
                    }
                }
                String table = copy[1].substring(0, copy[1].indexOf(' '));
                try (Statement statement = to.createStatement();
                     ResultSet hasId = statement.executeQuery(
                             "SELECT CASE WHEN EXISTS (SELECT 1 FROM information_schema.columns "
                                     + "WHERE table_schema = current_schema() AND table_name = '" + table
                                     + "' AND column_name = 'id') "
                                     + "THEN pg_get_serial_sequence('" + table + "', 'id') ELSE NULL END IS NOT NULL")) {
                    hasId.next();
                    if (hasId.getBoolean(1)) {
                        statement.execute("SELECT setval(pg_get_serial_sequence('" + table + "', 'id'), "
                                + "COALESCE((SELECT MAX(id) FROM " + table + "), 1))");
                    }
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось перенести тестовые данные", e);
        }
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
