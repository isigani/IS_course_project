package ru.itmo.sharely.common.events;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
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

    public String text(String key, String defaultValue) {
        return payload.get(key) == null ? defaultValue : text(key);
    }

    public long number(String key, long defaultValue) {
        return payload.get(key) == null ? defaultValue : number(key);
    }

    public long number(String key) {
        try {
            return decimal(key).longValueExact();
        } catch (ArithmeticException e) {
            throw EventHandler.rejected("Ожидалось целое число в поле " + key);
        }
    }

    public BigDecimal decimal(String key) {
        Object value = payload.get(key);
        if (value instanceof Number n) {
            try {
                return new BigDecimal(n.toString());
            } catch (NumberFormatException e) {
                throw EventHandler.rejected("Некорректное число в поле " + key);
            }
        }
        throw EventHandler.rejected("В событии нет числового поля " + key);
    }

    public <E extends Enum<E>> E enumValue(String key, Class<E> type) {
        String value = text(key);
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException e) {
            throw EventHandler.rejected("Недопустимое значение поля " + key + ": " + value);
        }
    }

    public <E extends Enum<E>> E enumValue(String key, Class<E> type, E defaultValue) {
        return payload.get(key) == null ? defaultValue : enumValue(key, type);
    }

    public String idempotencyKey() {
        return "outbox-" + id;
    }
}
