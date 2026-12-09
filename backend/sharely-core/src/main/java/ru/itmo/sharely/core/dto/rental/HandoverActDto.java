package ru.itmo.sharely.core.dto.rental;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ru.itmo.sharely.core.entity.rental.HandoverAct;

import java.time.OffsetDateTime;

public final class HandoverActDto {

    private HandoverActDto() {
    }

    public record Request(
            @NotNull Long rentalId,
            @NotNull HandoverAct.Type actType,
            @NotNull Long employeeId,
            @NotNull Long pointId,
            @NotBlank String completeness,
            String comment,
            OffsetDateTime clientConfirmedAt
    ) {
    }

    public record Response(
            Long id,
            Long rentalId,
            HandoverAct.Type actType,
            Long employeeId,
            Long pointId,
            String completeness,
            String comment,
            OffsetDateTime clientConfirmedAt,
            OffsetDateTime createdAt
    ) {

        public static Response from(HandoverAct handoverAct) {
            return new Response(
                    handoverAct.getId(),
                    handoverAct.getRental().getId(),
                    handoverAct.getActType(),
                    handoverAct.getEmployee().getId(),
                    handoverAct.getPoint().getId(),
                    handoverAct.getCompleteness(),
                    handoverAct.getComment(),
                    handoverAct.getClientConfirmedAt(),
                    handoverAct.getCreatedAt()
            );
        }
    }
}
