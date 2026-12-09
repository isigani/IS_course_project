package ru.itmo.sharely.core.dto.user;

import jakarta.validation.constraints.NotNull;
import ru.itmo.sharely.core.entity.user.EmployeePoint;

public final class EmployeePointDto {

    private EmployeePointDto() {
    }

    public record Request(
            @NotNull Long userId,
            @NotNull Long pointId
    ) {
    }

    public record Response(
            Long userId,
            Long pointId
    ) {

        public static Response from(EmployeePoint employeePoint) {
            return new Response(
                    employeePoint.getId().getUserId(),
                    employeePoint.getId().getPointId()
            );
        }
    }
}
