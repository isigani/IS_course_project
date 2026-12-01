package ru.itmo.sharely.core.service;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.OutboxEventDto;
import ru.itmo.sharely.core.entity.OutboxEvent;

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
        if (request.status() != null) {
            outboxEvent.setStatus(request.status());
        }
        if (request.attempts() != null) {
            outboxEvent.setAttempts(request.attempts());
        }
        if (request.nextAttemptAt() != null) {
            outboxEvent.setNextAttemptAt(request.nextAttemptAt());
        }
        outboxEvent.setSentAt(request.sentAt());
    }
}
