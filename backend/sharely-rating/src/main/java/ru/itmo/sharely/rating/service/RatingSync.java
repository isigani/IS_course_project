package ru.itmo.sharely.rating.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import ru.itmo.sharely.common.events.OutgoingEvents;
import ru.itmo.sharely.rating.entity.Review;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class RatingSync {

    public static final String CLIENT_RATING = "CLIENT_RATING";
    public static final String REVIEW_SYNC = "REVIEW_SYNC";

    private final ObjectProvider<OutgoingEvents> events;

    public void rating(long clientId, int rating) {
        OutgoingEvents outgoing = events.getIfAvailable();
        if (outgoing != null) {
            outgoing.publish(CLIENT_RATING, Map.of("client_id", clientId, "rating", rating));
        }
    }

    public void review(Review review) {
        OutgoingEvents outgoing = events.getIfAvailable();
        if (outgoing == null) {
            return;
        }
        Map<String, Object> payload = new HashMap<>();
        payload.put("id", review.getId());
        payload.put("rental_id", review.getRentalId());
        payload.put("score", review.getScore());
        payload.put("text", review.getText());
        payload.put("hidden", Boolean.TRUE.equals(review.getHidden()));
        OffsetDateTime created = review.getCreatedAt() != null ? review.getCreatedAt() : OffsetDateTime.now();
        payload.put("created_at", created.toString());
        outgoing.publish(REVIEW_SYNC, payload);
    }
}
