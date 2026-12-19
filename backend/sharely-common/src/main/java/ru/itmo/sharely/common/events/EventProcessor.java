package ru.itmo.sharely.common.events;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "sharely.events.receiver-enabled", havingValue = "true")
public class EventProcessor {

    private final List<EventHandler> handlers;
    private final JdbcClient jdbc;

    @Transactional
    public void process(IncomingEvent event, String idempotencyKey) {
        String key = idempotencyKey == null || idempotencyKey.isBlank() ? event.idempotencyKey() : idempotencyKey;
        int inserted = jdbc.sql("INSERT INTO processed_event (event_key) VALUES (?) ON CONFLICT DO NOTHING")
                .param(key.length() > 100 ? key.substring(0, 100) : key)
                .update();
        if (inserted == 0) {
            log.atInfo()
                    .addKeyValue("eventId", event.id())
                    .addKeyValue("eventType", event.type())
                    .addKeyValue("eventKey", key)
                    .log("Событие уже обработано, повтор пропущен");
            return;
        }
        EventHandler handler = handlers.stream()
                .filter(h -> h.supports(event.type()))
                .findFirst()
                .orElseThrow(() -> EventHandler.rejected("Неизвестный тип события: " + event.type()));
        handler.handle(event);
        log.atInfo()
                .addKeyValue("eventId", event.id())
                .addKeyValue("eventType", event.type())
                .log("Событие обработано");
    }
}
