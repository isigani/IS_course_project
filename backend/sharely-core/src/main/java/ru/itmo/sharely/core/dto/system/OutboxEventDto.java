package ru.itmo.sharely.core.dto.system;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import ru.itmo.sharely.core.entity.system.OutboxEvent;

import java.time.OffsetDateTime;
import java.util.Map;

public final class OutboxEventDto {

    private OutboxEventDto() {
    }

    public record Request(
            @NotNull OutboxEvent.Target target,
            @NotBlank @Size(max = 50) String eventType,
            @NotNull Map<String, Object> payload,
            OutboxEvent.Status status,
            @PositiveOrZero Integer attempts,
            OffsetDateTime nextAttemptAt,
            OffsetDateTime sentAt
    ) {
    }

    public record Response(
            Long id,
            OutboxEvent.Target target,
            String eventType,
            Map<String, Object> payload,
            OutboxEvent.Status status,
            Integer attempts,
            OffsetDateTime nextAttemptAt,
            OffsetDateTime createdAt,
            OffsetDateTime sentAt
    ) {

        public static Response from(OutboxEvent outboxEvent) {
            return new Response(
                    outboxEvent.getId(),
                    outboxEvent.getTarget(),
                    outboxEvent.getEventType(),
                    outboxEvent.getPayload(),
                    outboxEvent.getStatus(),
                    outboxEvent.getAttempts(),
                    outboxEvent.getNextAttemptAt(),
                    outboxEvent.getCreatedAt(),
                    outboxEvent.getSentAt()
            );
        }
    }
}
