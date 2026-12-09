package ru.itmo.sharely.core.controller.catalog;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.catalog.PickupPointDto;
import ru.itmo.sharely.core.service.catalog.PickupPointService;

@Tag(name = "CRUD: Пункты выдачи", description = "Управление пунктами выдачи")
@RestController
@RequestMapping("/api/points")
public class PickupPointController extends CrudController<Long, PickupPointDto.Request, PickupPointDto.Response> {

    public PickupPointController(PickupPointService service) {
        super(service);
    }
}
