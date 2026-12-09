package ru.itmo.sharely.core.controller.system;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.system.OutboxEventDto;
import ru.itmo.sharely.core.service.system.OutboxEventService;

@Tag(name = "CRUD: Outbox-события", description = "Просмотр очереди outbox-событий")
@RestController
@RequestMapping("/api/outbox-events")
public class OutboxEventController extends CrudController<Long, OutboxEventDto.Request, OutboxEventDto.Response> {

    public OutboxEventController(OutboxEventService service) {
        super(service);
    }
}
