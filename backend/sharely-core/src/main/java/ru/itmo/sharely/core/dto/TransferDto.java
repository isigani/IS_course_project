package ru.itmo.sharely.core.dto;

import jakarta.validation.constraints.NotNull;
import ru.itmo.sharely.core.entity.Transfer;

import java.time.OffsetDateTime;

public final class TransferDto {

    private TransferDto() {
    }

    public record Request(
            @NotNull Long unitId,
            @NotNull Long fromPointId,
            @NotNull Long toPointId,
            Transfer.Status status,
            @NotNull Transfer.Reason reason,
            Long createdById,
            Long sentById,
            Long receivedById,
            OffsetDateTime sentAt,
            OffsetDateTime receivedAt
    ) {
    }

    public record Response(
            Long id,
            Long unitId,
            Long fromPointId,
            Long toPointId,
            Transfer.Status status,
            Transfer.Reason reason,
            Long createdById,
            Long sentById,
            Long receivedById,
            OffsetDateTime createdAt,
            OffsetDateTime sentAt,
            OffsetDateTime receivedAt
    ) {

        public static Response from(Transfer transfer) {
            return new Response(
                    transfer.getId(),
                    transfer.getUnit().getId(),
                    transfer.getFromPoint().getId(),
                    transfer.getToPoint().getId(),
                    transfer.getStatus(),
                    transfer.getReason(),
                    transfer.getCreatedBy() != null ? transfer.getCreatedBy().getId() : null,
                    transfer.getSentBy() != null ? transfer.getSentBy().getId() : null,
                    transfer.getReceivedBy() != null ? transfer.getReceivedBy().getId() : null,
                    transfer.getCreatedAt(),
                    transfer.getSentAt(),
                    transfer.getReceivedAt()
            );
        }
    }
}
