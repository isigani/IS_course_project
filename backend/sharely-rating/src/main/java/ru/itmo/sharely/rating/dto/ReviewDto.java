package ru.itmo.sharely.rating.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ru.itmo.sharely.rating.entity.Review;

import java.time.OffsetDateTime;

public final class ReviewDto {

    private ReviewDto() {
    }

    public record Request(
            @NotNull Long rentalId,
            @NotNull @Min(1) @Max(5) Integer score,
            @Size(max = 2000) String text,
            Boolean hidden
    ) {
    }

    public record Response(
            Long id,
            Long rentalId,
            Integer score,
            String text,
            Boolean hidden,
            OffsetDateTime createdAt
    ) {

        public static Response from(Review review) {
            return new Response(
                    review.getId(),
                    review.getRentalId(),
                    review.getScore(),
                    review.getText(),
                    review.getHidden(),
                    review.getCreatedAt()
            );
        }
    }
}
