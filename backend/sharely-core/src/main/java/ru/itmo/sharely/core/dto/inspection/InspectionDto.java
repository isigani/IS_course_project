package ru.itmo.sharely.core.dto.inspection;

import jakarta.validation.constraints.NotNull;
import ru.itmo.sharely.core.entity.inspection.Inspection;

import java.time.OffsetDateTime;

public final class InspectionDto {

    private InspectionDto() {
    }

    public record Request(
            @NotNull Long rentalId,
            @NotNull Long technicianId,
            Inspection.Result result,
            Boolean sanitized,
            String comment,
            OffsetDateTime finishedAt
    ) {
    }

    public record Response(
            Long id,
            Long rentalId,
            Long technicianId,
            Inspection.Result result,
            Boolean sanitized,
            String comment,
            OffsetDateTime startedAt,
            OffsetDateTime finishedAt
    ) {

        public static Response from(Inspection inspection) {
            return new Response(
                    inspection.getId(),
                    inspection.getRental().getId(),
                    inspection.getTechnician().getId(),
                    inspection.getResult(),
                    inspection.getSanitized(),
                    inspection.getComment(),
                    inspection.getStartedAt(),
                    inspection.getFinishedAt()
            );
        }
    }
}
