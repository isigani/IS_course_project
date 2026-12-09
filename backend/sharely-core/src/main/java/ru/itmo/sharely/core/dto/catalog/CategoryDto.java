package ru.itmo.sharely.core.dto.catalog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ru.itmo.sharely.core.entity.catalog.Category;

public final class CategoryDto {

    private CategoryDto() {
    }

    public record Request(
            @NotBlank @Size(max = 100) String name,
            String description
    ) {
    }

    public record Response(
            Long id,
            String name,
            String description
    ) {

        public static Response from(Category category) {
            return new Response(
                    category.getId(),
                    category.getName(),
                    category.getDescription()
            );
        }
    }
}
