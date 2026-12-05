package ru.itmo.sharely.core.integration;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.LockOptions;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import ru.itmo.sharely.core.entity.OutboxEvent;

import java.time.OffsetDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Component
public class OutboxDispatcher {

    private final EntityManager entityManager;
    private final TransactionTemplate transaction;
    private final ServiceClient serviceClient;
    private final IntegrationProperties.Outbox settings;

    public OutboxDispatcher(EntityManager entityManager, PlatformTransactionManager transactionManager,
                            ServiceClient serviceClient, IntegrationProperties properties) {
        this.entityManager = entityManager;
        this.transaction = new TransactionTemplate(transactionManager);
        this.serviceClient = serviceClient;
        this.settings = properties.outbox();
    }

    @Scheduled(fixedDelayString = "${sharely.integration.outbox.poll-interval:5s}")
    public void dispatch() {
        List<Long> due = transaction.execute(status -> entityManager.createQuery("""
                        SELECT e.id FROM OutboxEvent e
                        WHERE e.status = :status AND e.nextAttemptAt <= offset datetime
                        ORDER BY e.id""", Long.class)
                .setParameter("status", OutboxEvent.Status.NEW)
                .setMaxResults(settings.batchSize())
                .getResultList());
        Set<OutboxEvent.Target> unavailable = EnumSet.noneOf(OutboxEvent.Target.class);
        for (Long id : due) {
            transaction.executeWithoutResult(status -> deliver(id, unavailable));
        }
    }

    private void deliver(long id, Set<OutboxEvent.Target> unavailable) {
        OutboxEvent event = entityManager.find(OutboxEvent.class, id, LockModeType.PESSIMISTIC_WRITE,
                Map.of("jakarta.persistence.lock.timeout", LockOptions.SKIP_LOCKED));
        if (event == null || event.getStatus() != OutboxEvent.Status.NEW || unavailable.contains(event.getTarget())) {
            return;
        }
        try {
            serviceClient.deliver(event);
            event.setAttempts(event.getAttempts() + 1);
            event.setStatus(OutboxEvent.Status.SENT);
            event.setSentAt(OffsetDateTime.now());
            log(event, "Событие доставлено");
        } catch (CallNotPermittedException e) {
            unavailable.add(event.getTarget());
            log.atWarn()
                    .addKeyValue("target", event.getTarget())
                    .log("Сервис временно отключен автоматическим выключателем, доставка отложена");
        } catch (EventRejectedException e) {
            event.setAttempts(event.getAttempts() + 1);
            event.setStatus(OutboxEvent.Status.FAILED);
            log.atError().setCause(e)
                    .addKeyValue("eventId", event.getId())
                    .addKeyValue("target", event.getTarget())
                    .addKeyValue("eventType", event.getEventType())
                    .log("Сервис отклонил событие");
        } catch (ServiceUnavailableException e) {
            failedAttempt(event, e);
        }
    }

    private void failedAttempt(OutboxEvent event, ServiceUnavailableException e) {
        int attempts = event.getAttempts() + 1;
        event.setAttempts(attempts);
        if (attempts >= settings.maxAttempts()) {
            event.setStatus(OutboxEvent.Status.FAILED);
        } else {
            event.setNextAttemptAt(OffsetDateTime.now().plus(settings.backoff(attempts)));
        }
        log.atWarn()
                .addKeyValue("eventId", event.getId())
                .addKeyValue("target", event.getTarget())
                .addKeyValue("eventType", event.getEventType())
                .addKeyValue("attempts", attempts)
                .addKeyValue("status", event.getStatus())
                .addKeyValue("cause", e.getMessage())
                .log("Событие не доставлено");
    }

    private static void log(OutboxEvent event, String message) {
        log.atInfo()
                .addKeyValue("eventId", event.getId())
                .addKeyValue("target", event.getTarget())
                .addKeyValue("eventType", event.getEventType())
                .addKeyValue("attempts", event.getAttempts())
                .log(message);
    }
}
