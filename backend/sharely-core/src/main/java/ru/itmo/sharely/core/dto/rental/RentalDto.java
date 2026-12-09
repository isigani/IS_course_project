package ru.itmo.sharely.core.dto.rental;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import ru.itmo.sharely.core.entity.rental.Rental;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public final class RentalDto {

    private RentalDto() {
    }

    public record Request(
            @NotNull Long clientId,
            @NotNull Long unitId,
            @NotNull Long pointId,
            @NotNull LocalDate startDate,
            @NotNull LocalDate endDate,
            @NotNull Rental.DeliveryType deliveryType,
            @Size(max = 300) String deliveryAddress,
            @NotNull @Positive BigDecimal rentAmount,
            @Min(0) @Max(25) Integer discountPercent,
            @NotNull @Positive BigDecimal depositAmount,
            @PositiveOrZero BigDecimal penaltyAmount,
            Rental.Status status,
            @NotBlank @Pattern(regexp = "^[0-9]{6}$") String pickupCode,
            OffsetDateTime expiresAt,
            OffsetDateTime actualReturnAt
    ) {
    }

    public record Response(
            Long id,
            Long clientId,
            Long unitId,
            Long pointId,
            LocalDate startDate,
            LocalDate endDate,
            Rental.DeliveryType deliveryType,
            String deliveryAddress,
            BigDecimal rentAmount,
            Integer discountPercent,
            BigDecimal depositAmount,
            BigDecimal penaltyAmount,
            Rental.Status status,
            String pickupCode,
            OffsetDateTime createdAt,
            OffsetDateTime expiresAt,
            OffsetDateTime actualReturnAt
    ) {

        public static Response from(Rental rental) {
            return new Response(
                    rental.getId(),
                    rental.getClient().getId(),
                    rental.getUnit().getId(),
                    rental.getPoint().getId(),
                    rental.getStartDate(),
                    rental.getEndDate(),
                    rental.getDeliveryType(),
                    rental.getDeliveryAddress(),
                    rental.getRentAmount(),
                    rental.getDiscountPercent(),
                    rental.getDepositAmount(),
                    rental.getPenaltyAmount(),
                    rental.getStatus(),
                    rental.getPickupCode(),
                    rental.getCreatedAt(),
                    rental.getExpiresAt(),
                    rental.getActualReturnAt()
            );
        }
    }
}
