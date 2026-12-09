package ru.itmo.sharely.core.dto.catalog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ru.itmo.sharely.core.entity.catalog.PickupPoint;

public final class PickupPointDto {

    private PickupPointDto() {
    }

    public record Request(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Size(max = 300) String address,
            @Size(max = 100) String workHours,
            Boolean active
    ) {
    }

    public record Response(
            Long id,
            String name,
            String address,
            String workHours,
            Boolean active
    ) {

        public static Response from(PickupPoint pickupPoint) {
            return new Response(
                    pickupPoint.getId(),
                    pickupPoint.getName(),
                    pickupPoint.getAddress(),
                    pickupPoint.getWorkHours(),
                    pickupPoint.getActive()
            );
        }
    }
}
