package ru.itmo.sharely.common.events;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record IncomingEvent(
        @NotNull Long id,
        @NotBlank String type,
        @NotNull Map<String, Object> payload
) {

    public String text(String key) {
        Object value = payload.get(key);
        if (!(value instanceof String s) || s.isBlank()) {
            throw EventHandler.rejected("В событии нет поля " + key);
        }
        return s;
    }

    public long number(String key) {
        Object value = payload.get(key);
        if (value instanceof Number n) {
            return n.longValue();
        }
        throw EventHandler.rejected("В событии нет числового поля " + key);
    }

    public String idempotencyKey() {
        return "outbox-" + id;
    }
}
