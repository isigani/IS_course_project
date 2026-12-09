package ru.itmo.sharely.core.dto.inspection;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import ru.itmo.sharely.core.entity.inspection.DamagePrice;

import java.math.BigDecimal;

public final class DamagePriceDto {

    private DamagePriceDto() {
    }

    public record Request(
            @NotBlank @Size(max = 150) String name,
            @NotNull DamagePrice.Severity severity,
            @NotNull @Positive BigDecimal amount,
            Boolean active
    ) {
    }

    public record Response(
            Long id,
            String name,
            DamagePrice.Severity severity,
            BigDecimal amount,
            Boolean active
    ) {

        public static Response from(DamagePrice damagePrice) {
            return new Response(
                    damagePrice.getId(),
                    damagePrice.getName(),
                    damagePrice.getSeverity(),
                    damagePrice.getAmount(),
                    damagePrice.getActive()
            );
        }
    }
}
