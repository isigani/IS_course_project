package ru.itmo.sharely.core.dto.system;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ru.itmo.sharely.core.entity.system.Setting;

import java.time.OffsetDateTime;

public final class SettingDto {

    private SettingDto() {
    }

    public record Request(
            @NotBlank @Size(max = 64) String key,
            @NotBlank @Size(max = 500) String value,
            @NotNull Setting.ValueType valueType,
            @Size(max = 300) String description,
            Long updatedById
    ) {
    }

    public record Response(
            Long id,
            String key,
            String value,
            Setting.ValueType valueType,
            String description,
            Long updatedById,
            OffsetDateTime updatedAt
    ) {

        public static Response from(Setting setting) {
            return new Response(
                    setting.getId(),
                    setting.getKey(),
                    setting.getValue(),
                    setting.getValueType(),
                    setting.getDescription(),
                    setting.getUpdatedBy() != null ? setting.getUpdatedBy().getId() : null,
                    setting.getUpdatedAt()
            );
        }
    }
}
