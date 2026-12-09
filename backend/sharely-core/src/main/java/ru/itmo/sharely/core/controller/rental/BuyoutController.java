package ru.itmo.sharely.core.controller.rental;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.rental.BuyoutDto;
import ru.itmo.sharely.core.service.rental.BuyoutService;

@Tag(name = "CRUD: Выкупы", description = "Справочный CRUD по заявкам на выкуп")
@RestController
@RequestMapping("/api/buyouts")
public class BuyoutController extends CrudController<Long, BuyoutDto.Request, BuyoutDto.Response> {

    public BuyoutController(BuyoutService service) {
        super(service);
    }
}
