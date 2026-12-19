package ru.itmo.sharely.notify.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.notify.dto.NotificationDto;
import ru.itmo.sharely.notify.service.EmailSender;
import ru.itmo.sharely.notify.service.NotificationService;

import java.util.Map;

@Tag(name = "02. CRUD: Уведомления", description = "Справочный CRUD по уведомлениям")
@RestController
@RequestMapping("/api/notifications")
public class NotificationController extends CrudController<Long, NotificationDto.Request, NotificationDto.Response> {

    private final EmailSender mail;

    public NotificationController(NotificationService service, EmailSender mail) {
        super(service);
        this.mail = mail;
    }

    @GetMapping("/mail-status")
    public Map<String, Object> mailStatus() {
        return Map.of(
                "enabled", mail.enabled(),
                "from", mail.from(),
                "lastError", mail.lastError() == null ? "" : mail.lastError()
        );
    }
}
