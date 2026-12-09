package ru.itmo.sharely.core.controller.rental;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.rental.RentalDto;
import ru.itmo.sharely.core.service.rental.RentalService;

@Tag(name = "CRUD: Аренды", description = "Справочный CRUD по арендам")
@RestController
@RequestMapping("/api/rentals")
public class RentalController extends CrudController<Long, RentalDto.Request, RentalDto.Response> {

    public RentalController(RentalService service) {
        super(service);
    }
}
