package ru.itmo.sharely.core.dto.user;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import ru.itmo.sharely.core.entity.user.ClientProfile;
import ru.itmo.sharely.core.entity.user.PassportAccess;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public final class PassportDto {

    private PassportDto() {
    }

    public record Request(
            @NotNull @Pattern(regexp = "^[0-9]{4}$", message = "серия - 4 цифры") String series,
            @NotNull @Pattern(regexp = "^[0-9]{6}$", message = "номер - 6 цифр") String number,
            @NotNull @PastOrPresent LocalDate issueDate,
            @NotNull @Past LocalDate birthDate
    ) {

        @Override
        public String toString() {
            return "PassportDto.Request[hidden]";
        }
    }

    public record Mine(ClientProfile.Verification verification, String passport, LocalDate birthDate, String note) {
    }

    public record ForStaff(
            long rentalId,
            long clientId,
            String clientName,
            LocalDate birthDate,
            ClientProfile.Verification verification,
            String passport,
            LocalDate issueDate,
            boolean full
    ) {
    }

    public record Access(long id, long clientId, String clientName, long viewerId, String viewerName, String viewerRole,
                         long rentalId, OffsetDateTime viewedAt) {

        public static Access from(PassportAccess access) {
            return new Access(access.getId(), access.getClient().getId(), access.getClient().getUser().getFullName(),
                    access.getViewer().getId(), access.getViewer().getFullName(), access.getViewer().getRole().name(),
                    access.getRental().getId(), access.getViewedAt());
        }
    }
}
