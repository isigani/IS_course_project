package ru.itmo.sharely.rating.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ru.itmo.sharely.rating.entity.RatingEvent;

import java.time.OffsetDateTime;

public final class RatingEventDto {

    private RatingEventDto() {
    }

    public record Request(
            @NotNull Long clientId,
            Long rentalId,
            @NotNull RatingEvent.Type eventType,
            @NotNull @Min(-100) @Max(100) Integer delta,
            @NotNull @Min(0) @Max(100) Integer ratingAfter,
            @Size(max = 500) String comment
    ) {
    }

    public record Response(
            Long id,
            Long clientId,
            Long rentalId,
            RatingEvent.Type eventType,
            Integer delta,
            Integer ratingAfter,
            String comment,
            OffsetDateTime createdAt
    ) {

        public static Response from(RatingEvent ratingEvent) {
            return new Response(
                    ratingEvent.getId(),
                    ratingEvent.getClientId(),
                    ratingEvent.getRentalId(),
                    ratingEvent.getEventType(),
                    ratingEvent.getDelta(),
                    ratingEvent.getRatingAfter(),
                    ratingEvent.getComment(),
                    ratingEvent.getCreatedAt()
            );
        }
    }
}
