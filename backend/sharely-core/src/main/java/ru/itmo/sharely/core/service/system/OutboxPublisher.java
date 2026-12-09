package ru.itmo.sharely.core.service.system;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.entity.system.OutboxEvent;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OutboxPublisher {

    public static final String CABINET = "CABINET";
    public static final String EMAIL = "EMAIL";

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
    public void rating(long rentalId, String ratingEventType, int days) {
        publish(OutboxEvent.Target.RATING, "RATING_CHANGE", Map.of(
                "rental_id", rentalId,
                "event_type", ratingEventType,
                "days", days));
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void email(long userId, String type, String title, String body) {
        message(userId, EMAIL, type, title, body, Map.of());
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void notify(long userId, String type, String title, String body) {
        notify(userId, type, title, body, Map.of());
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void notify(long userId, String type, String title, String body, Map<String, Object> extra) {
        message(userId, CABINET, type, title, body, extra);
        message(userId, EMAIL, type, title, body, extra);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void notifyAll(Collection<Long> userIds, String type, String title, String body, Map<String, Object> extra) {
        userIds.forEach(userId -> notify(userId, type, title, body, extra));
    }

    private void message(long userId, String channel, String type, String title, String body,
                         Map<String, Object> extra) {
        Map<String, Object> payload = new HashMap<>(extra);
        payload.put("user_id", userId);
        payload.put("channel", channel);
        payload.put("title", title);
        payload.put("body", body);
        publish(OutboxEvent.Target.NOTIFY, type, payload);
    }

}
