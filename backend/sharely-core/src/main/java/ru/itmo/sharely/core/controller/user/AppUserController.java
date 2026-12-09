package ru.itmo.sharely.core.controller.user;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.user.AppUserDto;
import ru.itmo.sharely.core.service.user.AppUserService;

@Tag(name = "CRUD: Пользователи", description = "Управление учётными записями пользователей")
@RestController
@RequestMapping("/api/users")
public class AppUserController extends CrudController<Long, AppUserDto.Request, AppUserDto.Response> {

    public AppUserController(AppUserService service) {
        super(service);
    }
}
