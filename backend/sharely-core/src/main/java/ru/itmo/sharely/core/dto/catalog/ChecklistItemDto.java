package ru.itmo.sharely.core.dto.catalog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import ru.itmo.sharely.core.entity.catalog.ChecklistItem;

public final class ChecklistItemDto {

    private ChecklistItemDto() {
    }

    public record Request(
            @NotNull Long modelId,
            @NotBlank @Size(max = 300) String text,
            @NotNull @PositiveOrZero Integer sortOrder
    ) {
    }

    public record Response(
            Long id,
            Long modelId,
            String text,
            Integer sortOrder
    ) {

        public static Response from(ChecklistItem checklistItem) {
            return new Response(
                    checklistItem.getId(),
                    checklistItem.getModel().getId(),
                    checklistItem.getText(),
                    checklistItem.getSortOrder()
            );
        }
    }
}
