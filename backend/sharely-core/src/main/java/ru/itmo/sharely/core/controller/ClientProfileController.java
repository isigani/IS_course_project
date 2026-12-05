package ru.itmo.sharely.core.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.ClientProfileDto;
import ru.itmo.sharely.core.service.user.ClientProfileService;

@RestController
@RequestMapping("/api/clients")
public class ClientProfileController extends CrudController<Long, ClientProfileDto.Request, ClientProfileDto.Response> {

    public ClientProfileController(ClientProfileService service) {
        super(service);
    }
}
