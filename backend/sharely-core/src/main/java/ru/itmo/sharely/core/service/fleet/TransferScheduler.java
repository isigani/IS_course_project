package ru.itmo.sharely.core.service.fleet;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import ru.itmo.sharely.core.service.booking.BookingCreated;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "sharely.scheduling.enabled", havingValue = "true", matchIfMissing = true)
public class TransferScheduler {

    private final TransferPlanner planner;

    @Scheduled(cron = "${sharely.transfer.plan-cron:0 0 3 * * *}")
    public void nightly() {
        guarded(planner::planAll, "Ошибка ночного планирования перемещений");
    }

    @Scheduled(fixedDelayString = "${sharely.rental.automation-interval:30s}")
    public void stale() {
        guarded(planner::remindStale, "Ошибка проверки неотправленных перемещений");
    }

    @TransactionalEventListener
    public void onBooking(BookingCreated event) {
        guarded(() -> planner.planFor(event.modelId(), event.pointId()), "Ошибка планирования перемещения после брони");
    }

    private static void guarded(Runnable action, String message) {
        try {
            action.run();
        } catch (RuntimeException e) {
            log.atError().setCause(e).log(message);
        }
    }
}
