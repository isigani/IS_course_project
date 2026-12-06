package ru.itmo.sharely.rating.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.itmo.sharely.common.events.EventHandler;
import ru.itmo.sharely.common.events.IncomingEvent;
import ru.itmo.sharely.rating.entity.RatingEvent;

@Component
@RequiredArgsConstructor
public class RatingEventHandler implements EventHandler {

    public static final String RATING_CHANGE = "RATING_CHANGE";

    private static final int MAX_DAYS = 365;

    private final RatingService rating;

    @Override
    public boolean supports(String type) {
        return RATING_CHANGE.equals(type);
    }

    @Override
    public void handle(IncomingEvent event) {
        long days = event.number("days", 1);
        if (days < 1 || days > MAX_DAYS) {
            throw EventHandler.rejected("Число дней должно быть от 1 до " + MAX_DAYS);
        }
        rating.applyRule(event.number("rental_id"), event.enumValue("event_type", RatingEvent.Type.class),
                (int) days);
    }
}
