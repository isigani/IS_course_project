package ru.itmo.sharely.rating.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.itmo.sharely.rating.dto.RatingDto;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ClientRatingRepository {

    private static final String LEVEL_COLUMNS = """
            tl.code, tl.name, tl.min_rating, tl.max_rating, tl.deposit_coef, tl.max_days,
            tl.max_active_rentals, tl.max_cost_class, tl.discount_percent""";

    private final JdbcClient jdbc;

    public Optional<Long> clientOfRental(long rentalId) {
        return jdbc.sql("SELECT client_id FROM rental_client WHERE rental_id = ?")
                .param(rentalId).query(Long.class).optional();
    }

    public boolean rentalClosed(long rentalId) {
        return jdbc.sql("SELECT closed FROM rental_client WHERE rental_id = ?")
                .param(rentalId).query(Boolean.class).optional().orElse(false);
    }

    public Optional<Long> clientOfUser(long userId) {
        return jdbc.sql("SELECT client_id FROM client_rating WHERE user_id = ?")
                .param(userId).query(Long.class).optional();
    }

    public Optional<Integer> lockRating(long clientId) {
        return jdbc.sql("SELECT rating FROM client_rating WHERE client_id = ? FOR UPDATE")
                .param(clientId).query(Integer.class).optional();
    }

    public void updateRating(long clientId, int rating) {
        jdbc.sql("UPDATE client_rating SET rating = ? WHERE client_id = ?")
                .params(rating, clientId).update();
    }

    public void upsertClient(long clientId, long userId, Integer rating, OffsetDateTime bookingBlockedUntil) {
        jdbc.sql("""
                        INSERT INTO client_rating (client_id, user_id, rating, booking_blocked_until)
                        VALUES (?, ?, COALESCE(?, 50), ?)
                        ON CONFLICT (client_id) DO UPDATE
                        SET user_id = EXCLUDED.user_id,
                            booking_blocked_until = EXCLUDED.booking_blocked_until""")
                .params(clientId, userId, rating, bookingBlockedUntil)
                .update();
    }

    public void rememberRental(long rentalId, long clientId, boolean closed) {
        jdbc.sql("""
                        INSERT INTO rental_client (rental_id, client_id, closed) VALUES (?, ?, ?)
                        ON CONFLICT (rental_id) DO UPDATE
                        SET closed = rental_client.closed OR EXCLUDED.closed""")
                .params(rentalId, clientId, closed)
                .update();
    }

    public Optional<BigDecimal> settingNumber(String key) {
        return jdbc.sql("SELECT get_setting_num(?)")
                .param(key).query(BigDecimal.class).list().stream().filter(Objects::nonNull).findFirst();
    }

    public Optional<RatingDto.Summary> summary(long clientId) {
        return jdbc.sql("""
                        SELECT cr.client_id, cr.rating, cr.booking_blocked_until IS NOT NULL
                                   AND cr.booking_blocked_until > NOW() AS blocked,
                               %s
                        FROM client_rating cr
                        JOIN trust_level tl ON cr.rating BETWEEN tl.min_rating AND tl.max_rating
                        WHERE cr.client_id = ?""".formatted(LEVEL_COLUMNS))
                .param(clientId)
                .query((rs, row) -> RatingDto.Summary.of(rs.getLong("client_id"), rs.getInt("rating"),
                        rs.getBoolean("blocked"), level(rs), nextLevel(rs.getInt("max_rating")).orElse(null)))
                .optional();
    }

    private Optional<RatingDto.TrustLevel> nextLevel(int currentMax) {
        return jdbc.sql("""
                        SELECT %s FROM trust_level tl
                        WHERE tl.min_rating > ? ORDER BY tl.min_rating LIMIT 1""".formatted(LEVEL_COLUMNS))
                .param(currentMax)
                .query((rs, row) -> level(rs))
                .optional();
    }

    private static RatingDto.TrustLevel level(ResultSet rs) throws SQLException {
        return new RatingDto.TrustLevel(rs.getString("code"), rs.getString("name"), rs.getInt("min_rating"),
                rs.getInt("max_rating"), rs.getBigDecimal("deposit_coef"), rs.getInt("max_days"),
                rs.getInt("max_active_rentals"), rs.getString("max_cost_class"), rs.getInt("discount_percent"));
    }
}
