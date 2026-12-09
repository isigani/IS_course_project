package ru.itmo.sharely.core.dto.booking;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ru.itmo.sharely.core.entity.booking.DepositDispute;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public final class DisputeDto {

    private DisputeDto() {
    }

    public record OpenRequest(
            @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal claimedAmount,
            @NotBlank @Size(max = 2000) String reason
    ) {
    }

    public record ResolveRequest(
            boolean accepted,
            @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal compensation,
            @NotBlank @Size(max = 2000) String resolution
    ) {

        @AssertTrue(message = "Сумма компенсации указывается только при удовлетворении спора")
        public boolean isCompensationConsistent() {
            return accepted == (compensation != null);
        }
    }

    public record Response(
            long id,
            long rentalId,
            String clientName,
            String modelName,
            BigDecimal deposit,
            BigDecimal deduction,
            BigDecimal claimedAmount,
            String reason,
            DepositDispute.Status status,
            BigDecimal compensation,
            BigDecimal debtWrittenOff,
            BigDecimal refund,
            String resolution,
            OffsetDateTime createdAt,
            OffsetDateTime resolvedAt
    ) {
    }
}
