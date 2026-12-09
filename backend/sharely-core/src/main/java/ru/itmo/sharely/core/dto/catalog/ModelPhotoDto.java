package ru.itmo.sharely.core.dto.catalog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import ru.itmo.sharely.core.entity.catalog.ModelPhoto;

public final class ModelPhotoDto {

    private ModelPhotoDto() {
    }

    public record Request(
            @NotNull Long modelId,
            @NotBlank @Pattern(regexp = "^https?://.+") String url,
            @NotNull @PositiveOrZero Integer sortOrder
    ) {
    }

    public record Response(
            Long id,
            Long modelId,
            String url,
            Integer sortOrder
    ) {

        public static Response from(ModelPhoto modelPhoto) {
            return new Response(
                    modelPhoto.getId(),
                    modelPhoto.getModel().getId(),
                    modelPhoto.getUrl(),
                    modelPhoto.getSortOrder()
            );
        }
    }
}
