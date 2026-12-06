package ru.itmo.sharely.rating.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public final class RatingDto {

    private RatingDto() {
    }

    public record TrustLevel(
            String code,
            String name,
            int minRating,
            int maxRating,
            BigDecimal depositCoef,
            int maxDays,
            int maxActiveRentals,
            String maxCostClass,
            int discountPercent
    ) {
    }

    public record Summary(
            long clientId,
            int rating,
            boolean bookingBlocked,
            TrustLevel level,
            TrustLevel nextLevel,
            Integer pointsToNextLevel
    ) {

        public static Summary of(long clientId, int rating, boolean bookingBlocked, TrustLevel level,
                                 TrustLevel nextLevel) {
            return new Summary(clientId, rating, bookingBlocked, level, nextLevel,
                    nextLevel == null ? null : nextLevel.minRating() - rating);
        }
    }

    public record AdjustRequest(
            @NotNull @Min(-100) @Max(100) Integer delta,
            @NotBlank @Size(max = 500) String comment
    ) {
    }

    public record LeaveReviewRequest(
            @NotNull Long rentalId,
            @NotNull @Min(1) @Max(5) Integer score,
            @Size(max = 2000) String text
    ) {
    }
}
