package ru.itmo.sharely.rating.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.itmo.sharely.common.events.EventHandler;
import ru.itmo.sharely.common.events.IncomingEvent;
import ru.itmo.sharely.rating.entity.RatingEvent;
import java.util.Set;
import java.time.OffsetDateTime;
import ru.itmo.sharely.rating.repository.ClientRatingRepository;

@Component
@RequiredArgsConstructor
public class RatingEventHandler implements EventHandler {

    public static final String RATING_CHANGE = "RATING_CHANGE";
    public static final String CLIENT_SYNC = "CLIENT_SYNC";
    public static final String RENTAL_CLOSED = "RENTAL_CLOSED";
    private static final Set<String> TYPES = Set.of(RATING_CHANGE, CLIENT_SYNC, RENTAL_CLOSED);

    private static final int MAX_DAYS = 365;

    private final RatingService rating;
    private final ClientRatingRepository clients;

    @Override
    public boolean supports(String type) {
        return TYPES.contains(type);
    }

    @Override
    public void handle(IncomingEvent event) {

        if (event.payload().get("client_id") != null) {
            syncClient(event);
        }
        if (CLIENT_SYNC.equals(event.type())) {
            return;
        }
        if (RENTAL_CLOSED.equals(event.type())) {
            clients.rememberRental(event.number("rental_id"), event.number("client_id"), true);
            return;
        }
        if (event.payload().get("client_id") != null) {
            clients.rememberRental(event.number("rental_id"), event.number("client_id"), false);
        }
        long days = event.number("days", 1);
        if (days < 1 || days > MAX_DAYS) {
            throw EventHandler.rejected("Число дней должно быть от 1 до " + MAX_DAYS);
        }
        rating.applyRule(event.number("rental_id"), event.enumValue("event_type", RatingEvent.Type.class),
                (int) days);
    }

    private void syncClient(IncomingEvent event) {
        Object blocked = event.payload().get("booking_blocked_until");
        OffsetDateTime blockedUntil = blocked instanceof String text && !text.isBlank()
                ? OffsetDateTime.parse(text) : null;
        Integer current = event.payload().get("rating") == null ? null : (int) event.number("rating");
        clients.upsertClient(event.number("client_id"), event.number("user_id"), current, blockedUntil);
    }
}
