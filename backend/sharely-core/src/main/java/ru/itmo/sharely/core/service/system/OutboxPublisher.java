package ru.itmo.sharely.core.service.system;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.entity.OutboxEvent;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class OutboxPublisher {

    private final EntityRepository repository;

    @Transactional(propagation = Propagation.MANDATORY)
    public void publish(OutboxEvent.Target target, String eventType, Map<String, Object> payload) {
        OutboxEvent event = new OutboxEvent();
        event.setTarget(target);
        event.setEventType(eventType);
        event.setPayload(payload);
        repository.save(event);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void email(long userId, String type, String title, String body) {
        publish(OutboxEvent.Target.NOTIFY, type, Map.of(
                "user_id", userId,
                "channel", "EMAIL",
                "title", title,
                "body", body));
    }
}
