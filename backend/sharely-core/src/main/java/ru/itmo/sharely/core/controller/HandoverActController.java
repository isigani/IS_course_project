package ru.itmo.sharely.core.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.HandoverActDto;
import ru.itmo.sharely.core.service.rental.HandoverActService;

@RestController
@RequestMapping("/api/acts")
public class HandoverActController extends CrudController<Long, HandoverActDto.Request, HandoverActDto.Response> {

    public HandoverActController(HandoverActService service) {
        super(service);
    }
}
