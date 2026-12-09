package ru.itmo.sharely.core.controller.system;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.system.SettingDto;
import ru.itmo.sharely.core.service.system.SettingService;

@Tag(name = "CRUD: Настройки", description = "Бизнес-правила и настройки системы")
@RestController
@RequestMapping("/api/settings")
public class SettingController extends CrudController<Long, SettingDto.Request, SettingDto.Response> {

    public SettingController(SettingService service) {
        super(service);
    }
}
