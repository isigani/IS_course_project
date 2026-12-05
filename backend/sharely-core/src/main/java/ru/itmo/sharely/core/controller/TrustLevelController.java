package ru.itmo.sharely.core.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.TrustLevelDto;
import ru.itmo.sharely.core.service.user.TrustLevelService;

@RestController
@RequestMapping("/api/trust-levels")
public class TrustLevelController extends CrudController<Integer, TrustLevelDto.Request, TrustLevelDto.Response> {

    public TrustLevelController(TrustLevelService service) {
        super(service);
    }
}
