package ru.itmo.sharely.core.dto.user;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import ru.itmo.sharely.core.entity.catalog.EquipmentModel;
import ru.itmo.sharely.core.entity.user.TrustLevel;

import java.math.BigDecimal;

public final class TrustLevelDto {

    private TrustLevelDto() {
    }

    public record Request(
            @NotNull Integer id,
            @NotBlank @Size(max = 10) String code,
            @NotBlank @Size(max = 30) String name,
            @NotNull @Min(0) @Max(100) Integer minRating,
            @NotNull @Min(0) @Max(100) Integer maxRating,
            @NotNull @Positive BigDecimal depositCoef,
            @NotNull @PositiveOrZero Integer maxDays,
            @NotNull @PositiveOrZero Integer maxActiveRentals,
            EquipmentModel.CostClass maxCostClass,
            @Min(0) @Max(25) Integer discountPercent
    ) {
    }

    public record Response(
            Integer id,
            String code,
            String name,
            Integer minRating,
            Integer maxRating,
            BigDecimal depositCoef,
            Integer maxDays,
            Integer maxActiveRentals,
            EquipmentModel.CostClass maxCostClass,
            Integer discountPercent
    ) {

        public static Response from(TrustLevel trustLevel) {
            return new Response(
                    trustLevel.getId(),
                    trustLevel.getCode(),
                    trustLevel.getName(),
                    trustLevel.getMinRating(),
                    trustLevel.getMaxRating(),
                    trustLevel.getDepositCoef(),
                    trustLevel.getMaxDays(),
                    trustLevel.getMaxActiveRentals(),
                    trustLevel.getMaxCostClass(),
                    trustLevel.getDiscountPercent()
            );
        }
    }
}
