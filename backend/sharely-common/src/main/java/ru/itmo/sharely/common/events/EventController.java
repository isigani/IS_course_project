package ru.itmo.sharely.common.events;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@Tag(name = "Межсервисные события", description = "Приём outbox-событий от ядра (роль SERVICE)")
@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
@ConditionalOnProperty(name = "sharely.events.receiver-enabled", havingValue = "true")
public class EventController {

    private final List<EventHandler> handlers;

    @PostMapping
    @Transactional
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void receive(@Valid @RequestBody IncomingEvent event) {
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
