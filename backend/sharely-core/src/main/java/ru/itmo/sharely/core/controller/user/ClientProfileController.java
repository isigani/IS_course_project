package ru.itmo.sharely.core.controller.user;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.user.ClientProfileDto;
import ru.itmo.sharely.core.service.user.ClientProfileService;

@Tag(name = "CRUD: Профили клиентов", description = "Управление профилями клиентов")
@RestController
@RequestMapping("/api/clients")
public class ClientProfileController extends CrudController<Long, ClientProfileDto.Request, ClientProfileDto.Response> {

    public ClientProfileController(ClientProfileService service) {
        super(service);
    }
}
