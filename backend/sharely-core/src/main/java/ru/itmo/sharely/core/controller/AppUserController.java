package ru.itmo.sharely.core.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.AppUserDto;
import ru.itmo.sharely.core.service.user.AppUserService;

@RestController
@RequestMapping("/api/users")
public class AppUserController extends CrudController<Long, AppUserDto.Request, AppUserDto.Response> {

    public AppUserController(AppUserService service) {
        super(service);
    }
}
