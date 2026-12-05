package ru.itmo.sharely.core.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.OutboxEventDto;
import ru.itmo.sharely.core.service.system.OutboxEventService;

@RestController
@RequestMapping("/api/outbox-events")
public class OutboxEventController extends CrudController<Long, OutboxEventDto.Request, OutboxEventDto.Response> {

    public OutboxEventController(OutboxEventService service) {
        super(service);
    }
}
