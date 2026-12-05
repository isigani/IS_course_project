package ru.itmo.sharely.core.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.PickupPointDto;
import ru.itmo.sharely.core.service.catalog.PickupPointService;

@RestController
@RequestMapping("/api/points")
public class PickupPointController extends CrudController<Long, PickupPointDto.Request, PickupPointDto.Response> {

    public PickupPointController(PickupPointService service) {
        super(service);
    }
}
