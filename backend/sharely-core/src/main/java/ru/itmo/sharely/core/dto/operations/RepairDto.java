package ru.itmo.sharely.core.dto.operations;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ru.itmo.sharely.core.entity.fleet.EquipmentUnit;
import ru.itmo.sharely.core.entity.operations.Repair;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public final class RepairDto {

    private RepairDto() {
    }

    public record SendRequest(@NotNull Long unitId, @NotBlank @Size(max = 2000) String reason) {
    }

    public record CompleteRequest(
            @NotNull @DecimalMin("0") @Digits(integer = 10, fraction = 2) BigDecimal cost,
            @NotBlank @Size(max = 2000) String workDone
    ) {
    }

    public record Response(
            long id,
            long unitId,
            String inventoryNumber,
            String modelName,
            long pointId,
            EquipmentUnit.Status unitStatus,
            Long inspectionId,
            String reason,
            OffsetDateTime sentAt,
            OffsetDateTime returnedAt,
            BigDecimal cost,
            String workDone,
            List<Long> affectedRentals
    ) {

        public static Response from(Repair repair, List<Long> affectedRentals) {
            EquipmentUnit unit = repair.getUnit();
            return new Response(repair.getId(), unit.getId(), unit.getInventoryNumber(), unit.getModel().getName(),
                    unit.getPoint().getId(), unit.getStatus(),
                    repair.getInspection() != null ? repair.getInspection().getId() : null, repair.getReason(),
                    repair.getSentAt(), repair.getReturnedAt(), repair.getCost(), repair.getWorkDone(),
                    affectedRentals);
        }
    }
}
