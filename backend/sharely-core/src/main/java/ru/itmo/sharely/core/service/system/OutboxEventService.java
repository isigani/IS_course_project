package ru.itmo.sharely.core.service.system;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.system.OutboxEventDto;
import ru.itmo.sharely.core.entity.system.OutboxEvent;

@Service
public class OutboxEventService extends CrudService<OutboxEvent, Long, OutboxEventDto.Request, OutboxEventDto.Response> {

    public OutboxEventService(EntityRepository repository) {
        super(repository, OutboxEvent.class, OutboxEvent::new, OutboxEventDto.Response::from);
    }

    @Override
    protected void apply(OutboxEvent outboxEvent, OutboxEventDto.Request request) {
        outboxEvent.setTarget(request.target());
        outboxEvent.setEventType(request.eventType());
        outboxEvent.setPayload(request.payload());
        setIfPresent(request.status(), outboxEvent::setStatus);
        setIfPresent(request.attempts(), outboxEvent::setAttempts);
        setIfPresent(request.nextAttemptAt(), outboxEvent::setNextAttemptAt);
        outboxEvent.setSentAt(request.sentAt());
    }
}
