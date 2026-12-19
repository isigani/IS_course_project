package ru.itmo.sharely.payment.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class RentalOwnerRepository {

    private final JdbcClient jdbc;

    public boolean known(long rentalId) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM rental_owner WHERE rental_id = ?)")
                .param(rentalId)
                .query(Boolean.class)
                .single();
    }

    public void remember(long rentalId, long userId) {
        jdbc.sql("""
                        INSERT INTO rental_owner (rental_id, user_id) VALUES (?, ?)
                        ON CONFLICT (rental_id) DO UPDATE SET user_id = EXCLUDED.user_id""")
                .params(rentalId, userId)
                .update();
    }
}
