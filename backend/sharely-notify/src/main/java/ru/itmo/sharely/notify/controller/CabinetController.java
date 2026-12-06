package ru.itmo.sharely.notify.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.notify.dto.NotificationDto;
import ru.itmo.sharely.notify.service.CabinetService;

@RestController
@RequestMapping("/api/cabinet/notifications")
@RequiredArgsConstructor
public class CabinetController {

    private final CabinetService cabinet;

    @GetMapping
    public Page<NotificationDto.Response> mine(Pageable pageable) {
        return cabinet.mine(pageable);
    }

    @GetMapping("/unread")
    public NotificationDto.Unread unread() {
        return cabinet.unread();
    }

    @PostMapping("/{id}/read")
    public NotificationDto.Response read(@PathVariable long id) {
        return cabinet.read(id);
    }

    @PostMapping("/read-all")
    public NotificationDto.Unread readAll() {
        return cabinet.readAll();
    }
}
