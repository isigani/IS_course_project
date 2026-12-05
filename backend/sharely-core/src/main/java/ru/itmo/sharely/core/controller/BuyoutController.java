package ru.itmo.sharely.core.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.BuyoutDto;
import ru.itmo.sharely.core.service.rental.BuyoutService;

@RestController
@RequestMapping("/api/buyouts")
public class BuyoutController extends CrudController<Long, BuyoutDto.Request, BuyoutDto.Response> {

    public BuyoutController(BuyoutService service) {
        super(service);
    }
}
