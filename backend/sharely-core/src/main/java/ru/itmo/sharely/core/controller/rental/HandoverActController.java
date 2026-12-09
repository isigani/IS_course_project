package ru.itmo.sharely.core.controller.rental;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.rental.HandoverActDto;
import ru.itmo.sharely.core.service.rental.HandoverActService;

@Tag(name = "CRUD: Акты приёма-передачи", description = "Справочный CRUD по актам")
@RestController
@RequestMapping("/api/acts")
public class HandoverActController extends CrudController<Long, HandoverActDto.Request, HandoverActDto.Response> {

    public HandoverActController(HandoverActService service) {
        super(service);
    }
}
