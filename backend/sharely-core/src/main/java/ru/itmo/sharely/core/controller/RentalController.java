package ru.itmo.sharely.core.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.RentalDto;
import ru.itmo.sharely.core.service.rental.RentalService;

@RestController
@RequestMapping("/api/rentals")
public class RentalController extends CrudController<Long, RentalDto.Request, RentalDto.Response> {

    public RentalController(RentalService service) {
        super(service);
    }
}
