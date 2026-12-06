package ru.itmo.sharely.rating.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.itmo.sharely.rating.dto.RatingDto;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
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
        return jdbc.sql("SELECT client_id FROM sharely_core.rental WHERE id = ?")
                .param(rentalId).query(Long.class).optional();
    }

    public Optional<Long> clientOfUser(long userId) {
        return jdbc.sql("SELECT id FROM sharely_core.client_profile WHERE user_id = ?")
                .param(userId).query(Long.class).optional();
    }

    public Optional<Integer> lockRating(long clientId) {
        return jdbc.sql("SELECT rating FROM sharely_core.client_profile WHERE id = ? FOR UPDATE")
                .param(clientId).query(Integer.class).optional();
    }

    public void updateRating(long clientId, int rating) {
        jdbc.sql("UPDATE sharely_core.client_profile SET rating = ? WHERE id = ?")
                .params(rating, clientId).update();
    }

    public Optional<BigDecimal> settingNumber(String key) {
        return jdbc.sql("SELECT sharely_core.get_setting_num(?)")
                .param(key).query(BigDecimal.class).list().stream().filter(Objects::nonNull).findFirst();
    }

    public Optional<RatingDto.Summary> summary(long clientId) {
        return jdbc.sql("""
                        SELECT cp.id, cp.rating, cp.booking_blocked_until IS NOT NULL
                                   AND cp.booking_blocked_until > NOW() AS blocked,
                               %s
                        FROM sharely_core.client_profile cp
                        JOIN sharely_core.trust_level tl ON tl.id = cp.trust_level_id
                        WHERE cp.id = ?""".formatted(LEVEL_COLUMNS))
                .param(clientId)
                .query((rs, row) -> RatingDto.Summary.of(rs.getLong("id"), rs.getInt("rating"),
                        rs.getBoolean("blocked"), level(rs), nextLevel(rs.getInt("max_rating")).orElse(null)))
                .optional();
    }

    private Optional<RatingDto.TrustLevel> nextLevel(int currentMax) {
        return jdbc.sql("""
                        SELECT %s FROM sharely_core.trust_level tl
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
