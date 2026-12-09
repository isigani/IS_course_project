package ru.itmo.sharely.core.dto.rental;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import ru.itmo.sharely.core.entity.rental.Buyout;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public final class BuyoutDto {

    private BuyoutDto() {
    }

    public record Request(
            @NotNull Long rentalId,
            @NotNull @Positive BigDecimal price,
            @NotNull @PositiveOrZero BigDecimal rentCredit,
            @NotNull @PositiveOrZero BigDecimal depositCredit,
            Buyout.Status status
    ) {
    }

    public record Response(
            Long id,
            Long rentalId,
            BigDecimal price,
            BigDecimal rentCredit,
            BigDecimal depositCredit,
            Buyout.Status status,
            OffsetDateTime createdAt
    ) {

        public static Response from(Buyout buyout) {
            return new Response(
                    buyout.getId(),
                    buyout.getRental().getId(),
                    buyout.getPrice(),
                    buyout.getRentCredit(),
                    buyout.getDepositCredit(),
                    buyout.getStatus(),
                    buyout.getCreatedAt()
            );
        }
    }
}
