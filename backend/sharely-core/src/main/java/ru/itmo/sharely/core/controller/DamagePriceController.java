package ru.itmo.sharely.core.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.DamagePriceDto;
import ru.itmo.sharely.core.service.inspection.DamagePriceService;

@RestController
@RequestMapping("/api/damage-prices")
public class DamagePriceController extends CrudController<Long, DamagePriceDto.Request, DamagePriceDto.Response> {

    public DamagePriceController(DamagePriceService service) {
        super(service);
    }
}
