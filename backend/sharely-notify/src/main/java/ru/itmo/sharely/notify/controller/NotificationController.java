package ru.itmo.sharely.notify.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.notify.dto.NotificationDto;
import ru.itmo.sharely.notify.service.NotificationService;

@Tag(name = "02. CRUD: Уведомления", description = "Справочный CRUD по уведомлениям")
@RestController
@RequestMapping("/api/notifications")
public class NotificationController extends CrudController<Long, NotificationDto.Request, NotificationDto.Response> {

    public NotificationController(NotificationService service) {
        super(service);
    }
}
