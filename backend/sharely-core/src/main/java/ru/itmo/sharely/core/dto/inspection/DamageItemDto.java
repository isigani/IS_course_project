package ru.itmo.sharely.core.dto.inspection;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import ru.itmo.sharely.core.entity.inspection.DamageItem;

import java.math.BigDecimal;

public final class DamageItemDto {

    private DamageItemDto() {
    }

    public record Request(
            @NotNull Long inspectionId,
            @NotNull Long damagePriceId,
            @Positive Integer quantity,
            @PositiveOrZero BigDecimal amount,
            @NotBlank @Pattern(regexp = "^https?://.+") String photoUrl,
            String comment
    ) {
    }

    public record Response(
            Long inspectionId,
            Long damagePriceId,
            Integer quantity,
            BigDecimal amount,
            String photoUrl,
            String comment
    ) {

        public static Response from(DamageItem damageItem) {
            return new Response(
                    damageItem.getId().getInspectionId(),
                    damageItem.getId().getDamagePriceId(),
                    damageItem.getQuantity(),
                    damageItem.getAmount(),
                    damageItem.getPhotoUrl(),
                    damageItem.getComment()
            );
        }
    }
}
