package ru.itmo.sharely.core.dto.catalog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import ru.itmo.sharely.core.entity.catalog.EquipmentModel;

import java.math.BigDecimal;
import java.util.Map;

public final class EquipmentModelDto {

    private EquipmentModelDto() {
    }

    public record Request(
            @NotNull Long categoryId,
            @NotBlank @Size(max = 150) String name,
            String description,
            Map<String, Object> specs,
            @Pattern(regexp = "^https?://.+") String instructionUrl,
            @NotNull @Positive BigDecimal dailyRate,
            @NotNull @Positive BigDecimal baseDeposit,
            @NotNull EquipmentModel.CostClass costClass,
            Boolean buyoutAllowed,
            Boolean published
    ) {
    }

    public record Response(
            Long id,
            Long categoryId,
            String name,
            String description,
            Map<String, Object> specs,
            String instructionUrl,
            BigDecimal dailyRate,
            BigDecimal baseDeposit,
            EquipmentModel.CostClass costClass,
            Boolean buyoutAllowed,
            Boolean published
    ) {

        public static Response from(EquipmentModel equipmentModel) {
            return new Response(
                    equipmentModel.getId(),
                    equipmentModel.getCategory().getId(),
                    equipmentModel.getName(),
                    equipmentModel.getDescription(),
                    equipmentModel.getSpecs(),
                    equipmentModel.getInstructionUrl(),
                    equipmentModel.getDailyRate(),
                    equipmentModel.getBaseDeposit(),
                    equipmentModel.getCostClass(),
                    equipmentModel.getBuyoutAllowed(),
                    equipmentModel.getPublished()
            );
        }
    }
}
