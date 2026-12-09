package ru.itmo.sharely.core.dto.rental;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import ru.itmo.sharely.core.entity.rental.ActPhoto;

import java.time.OffsetDateTime;

public final class ActPhotoDto {

    private ActPhotoDto() {
    }

    public record Request(
            @NotNull Long actId,
            @NotBlank @Pattern(regexp = "^https?://.+") String url
    ) {
    }

    public record Response(
            Long id,
            Long actId,
            String url,
            OffsetDateTime takenAt
    ) {

        public static Response from(ActPhoto actPhoto) {
            return new Response(
                    actPhoto.getId(),
                    actPhoto.getAct().getId(),
                    actPhoto.getUrl(),
                    actPhoto.getTakenAt()
            );
        }
    }
}
