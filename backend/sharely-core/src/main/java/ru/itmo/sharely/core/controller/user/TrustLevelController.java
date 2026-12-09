package ru.itmo.sharely.core.controller.user;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.user.TrustLevelDto;
import ru.itmo.sharely.core.service.user.TrustLevelService;

@Tag(name = "CRUD: Уровни доверия", description = "Справочник уровней доверия и залогов")
@RestController
@RequestMapping("/api/trust-levels")
public class TrustLevelController extends CrudController<Integer, TrustLevelDto.Request, TrustLevelDto.Response> {

    public TrustLevelController(TrustLevelService service) {
        super(service);
    }
}
