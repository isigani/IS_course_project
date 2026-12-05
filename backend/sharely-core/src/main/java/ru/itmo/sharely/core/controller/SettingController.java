package ru.itmo.sharely.core.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.SettingDto;
import ru.itmo.sharely.core.service.system.SettingService;

@RestController
@RequestMapping("/api/settings")
public class SettingController extends CrudController<Long, SettingDto.Request, SettingDto.Response> {

    public SettingController(SettingService service) {
        super(service);
    }
}
