package ru.itmo.sharely.core.dto.user;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.PositiveOrZero;
import ru.itmo.sharely.core.entity.user.ClientProfile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public final class ClientProfileDto {

    private ClientProfileDto() {
    }

    public record Request(
            @NotNull Long userId,
            @NotNull @Past LocalDate birthDate,
            ClientProfile.Verification verification,
            Long verifiedById,
            OffsetDateTime verifiedAt,
            @Min(0) @Max(100) Integer rating,
            @PositiveOrZero BigDecimal debt,
            OffsetDateTime bookingBlockedUntil,
            @NotNull OffsetDateTime pdConsentAt
    ) {
    }

    public record Response(
            Long id,
            Long userId,
            LocalDate birthDate,
            ClientProfile.Verification verification,
            Long verifiedById,
            OffsetDateTime verifiedAt,
            Integer rating,
            Integer trustLevelId,
            BigDecimal debt,
            OffsetDateTime bookingBlockedUntil,
            OffsetDateTime pdConsentAt
    ) {

        public static Response from(ClientProfile clientProfile) {
            return new Response(
                    clientProfile.getId(),
                    clientProfile.getUser().getId(),
                    clientProfile.getBirthDate(),
                    clientProfile.getVerification(),
                    clientProfile.getVerifiedBy() != null ? clientProfile.getVerifiedBy().getId() : null,
                    clientProfile.getVerifiedAt(),
                    clientProfile.getRating(),
                    clientProfile.getTrustLevel() != null ? clientProfile.getTrustLevel().getId() : null,
                    clientProfile.getDebt(),
                    clientProfile.getBookingBlockedUntil(),
                    clientProfile.getPdConsentAt()
            );
        }
    }
}
