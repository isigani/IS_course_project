package ru.itmo.sharely.core.dto.fleet;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import ru.itmo.sharely.core.entity.fleet.EquipmentUnit;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public final class EquipmentUnitDto {

    private EquipmentUnitDto() {
    }

    public record Request(
            @NotNull Long modelId,
            @NotBlank @Size(max = 30) String inventoryNumber,
            @NotNull Long pointId,
            EquipmentUnit.Status status,
            @Positive BigDecimal buyoutPrice
    ) {
    }

    public record Response(
            Long id,
            Long modelId,
            String inventoryNumber,
            Long pointId,
            EquipmentUnit.Status status,
            BigDecimal buyoutPrice,
            OffsetDateTime createdAt
    ) {

        public static Response from(EquipmentUnit equipmentUnit) {
            return new Response(
                    equipmentUnit.getId(),
                    equipmentUnit.getModel().getId(),
                    equipmentUnit.getInventoryNumber(),
                    equipmentUnit.getPoint().getId(),
                    equipmentUnit.getStatus(),
                    equipmentUnit.getBuyoutPrice(),
                    equipmentUnit.getCreatedAt()
            );
        }
    }
}
