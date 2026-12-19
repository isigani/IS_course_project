package ru.itmo.sharely.common.events;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Межсервисные события", description = "Приём outbox-событий от ядра (роль SERVICE)")
@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
@ConditionalOnProperty(name = "sharely.events.receiver-enabled", havingValue = "true")
public class EventController {

    private final EventProcessor processor;

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void receive(@Valid @RequestBody IncomingEvent event,
                        @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey) {
        processor.process(event, idempotencyKey);
    }
}
