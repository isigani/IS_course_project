package ru.itmo.sharely.core.service.booking;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RentalScheduler {

    private final RentalAutomation automation;

    @Scheduled(fixedDelayString = "${sharely.rental.automation-interval:30s}")
    public void run() {
        try {
            int confirmed = automation.confirmPaid();
            int extended = automation.applyPaidExtensions();
            int extensionsExpired = automation.expireUnpaidExtensions();
            int debtsPaid = automation.settlePaidDebts();
            int boughtOut = automation.completePaidBuyouts();
            automation.expireUnpaid();
            int refunded = automation.refundCancelledPayments();
            int noShows = automation.markNoShows();
            int reminded = automation.remindEnding();
            int overdue = automation.markOverdue();
            int blocked = automation.blockNotReturned();
            if (confirmed + extended + extensionsExpired + debtsPaid + boughtOut + refunded + noShows + reminded + overdue + blocked > 0) {
                log.atInfo()
                        .addKeyValue("confirmed", confirmed)
                        .addKeyValue("extended", extended)
                        .addKeyValue("extensionsExpired", extensionsExpired)
                        .addKeyValue("debtsPaid", debtsPaid)
                        .addKeyValue("boughtOut", boughtOut)
                        .addKeyValue("refunded", refunded)
                        .addKeyValue("noShows", noShows)
                        .addKeyValue("reminded", reminded)
                        .addKeyValue("overdue", overdue)
                        .addKeyValue("blocked", blocked)
                        .log("Автоматическая обработка аренд выполнена");
            }
        } catch (RuntimeException e) {
            log.atError().setCause(e).log("Ошибка автоматической обработки аренд");
        }
    }
}
