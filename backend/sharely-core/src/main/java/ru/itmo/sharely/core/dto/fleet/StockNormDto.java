package ru.itmo.sharely.core.dto.fleet;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import ru.itmo.sharely.core.entity.fleet.StockNorm;

public final class StockNormDto {

    private StockNormDto() {
    }

    public record Request(
            @NotNull Long modelId,
            @NotNull Long pointId,
            @NotNull @PositiveOrZero Integer minStock
    ) {
    }

    public record Response(
            Long modelId,
            Long pointId,
            Integer minStock
    ) {

        public static Response from(StockNorm stockNorm) {
            return new Response(
                    stockNorm.getId().getModelId(),
                    stockNorm.getId().getPointId(),
                    stockNorm.getMinStock()
            );
        }
    }
}
