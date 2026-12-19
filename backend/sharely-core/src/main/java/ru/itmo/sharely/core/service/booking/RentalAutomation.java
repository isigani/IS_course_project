package ru.itmo.sharely.core.service.booking;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.sharely.core.entity.rental.Rental;
import ru.itmo.sharely.core.repository.booking.DebtRepository;
import ru.itmo.sharely.core.repository.booking.RentalChangesRepository;
import ru.itmo.sharely.core.repository.rental.RentalRepository;
import ru.itmo.sharely.core.repository.system.RuleRepository;
import ru.itmo.sharely.core.service.user.DebtService;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class RentalAutomation {

    private static final String NOT_RETURNED = "NOT_RETURNED";
    private static final int BLOCK_YEARS = 100;

    private final RentalRepository rentals;
    private final RuleRepository rules;
    private final PricingService pricing;
    private final RentalEvents events;
    private final EntityManager entityManager;
    private final RentalChangesRepository changes;
    private final ExtensionService extensions;
    private final BuyoutFlowService buyouts;
    private final DebtRepository debts;
    private final DebtService debtService;

    public int confirmPaid() {
        return each(rentals.findPaidAwaiting(), Rental.Status.AWAITING_PAYMENT, rental -> {
            rental.setStatus(Rental.Status.CONFIRMED);
            events.notifyClient(rental, "BOOKING_CONFIRMED", "Бронь подтверждена",
                    "Бронь №" + rental.getId() + " оплачена. Код получения " + rental.getPickupCode()
                            + ", дата начала " + rental.getStartDate());
        }, "Бронь подтверждена после оплаты");
    }

    public int refundCancelledPayments() {
        return each(rentals.findCancelledPaidWithoutRefund(), Rental.Status.CANCELLED, rental -> {
            BigDecimal paid = rentals.paidRent(rental.getId()).orElse(BigDecimal.ZERO);
            events.refund(rental, paid);
            events.notifyClient(rental, "PAYMENT_REFUNDED", "Оплата возвращена",
                    "Бронь №" + rental.getId() + " была отменена до оплаты, " + paid + " ₽ вернутся на карту");
        }, "Возвращена оплата отмененной брони");
    }

    public int applyPaidExtensions() {
        int applied = 0;
        for (RentalChangesRepository.PaidExtension paid : changes.paidExtensions()) {
            if (extensions.applyPaid(paid)) {
                applied++;
            }
        }
        return applied;
    }

    public int settlePaidDebts() {
        List<DebtRepository.PaidDebt> paid = debts.paidUnsettled();
        paid.forEach(debtService::settle);
        return paid.size();
    }

    public int expireUnpaidExtensions() {
        List<RentalChangesRepository.ExpiredExtension> expired =
                changes.expiredExtensions(rules.integer(PricingService.HOLD_MINUTES));
        expired.forEach(extensions::expireUnpaid);
        return expired.size();
    }

    public int completePaidBuyouts() {
        int completed = 0;
        for (Long buyoutId : changes.paidPendingBuyouts()) {
            if (buyouts.completePaid(buyoutId)) {
                completed++;
            }
        }
        return completed;
    }

    public void expireUnpaid() {
        entityManager.createNativeQuery("CALL expire_unpaid_bookings()").executeUpdate();
    }

    public int markNoShows() {
        return each(rentals.findNoShows(), Rental.Status.CONFIRMED, rental -> {
            rental.setStatus(Rental.Status.NO_SHOW);
            BigDecimal refund = pricing.refundWithDayHeld(rentals.paidRent(rental.getId()).orElse(BigDecimal.ZERO),
                    rental);
            events.refund(rental, refund);
            events.rating(rental, "NO_SHOW");
            events.notifyClient(rental, "NO_SHOW", "Неявка за оборудованием",
                    "Вы не забрали оборудование по брони №" + rental.getId() + ". Удержана стоимость суток, к возврату "
                            + refund + " ₽");
        }, "Зафиксирована неявка");
    }

    public int remindEnding() {
        return each(rentals.findEndingSoon(), Rental.Status.ACTIVE, rental ->
                events.notifyClient(rental, "RENTAL_ENDING", "Аренда скоро закончится",
                        "Аренда №" + rental.getId() + " заканчивается " + rental.getEndDate()
                                + ". Верните оборудование в пункт, оформите возврат курьером или продлите аренду",
                        Map.of("end_date", rental.getEndDate().toString())), "Отправлено напоминание об окончании аренды");
    }

    public int markOverdue() {
        return each(rentals.findOverdue(), Rental.Status.ACTIVE, rental -> {
            rental.setStatus(Rental.Status.OVERDUE);
            events.notifyClient(rental, "OVERDUE", "Просрочка возврата",
                    "Срок аренды №" + rental.getId() + " закончился " + rental.getEndDate()
                            + ". За каждые сутки просрочки начисляется штраф");
        }, "Аренда просрочена");
    }

    public int blockNotReturned() {
        List<Long> ids = rentals.findNotReturned(rules.integer(PricingService.NOT_RETURNED_DAYS));
        return each(ids, Rental.Status.OVERDUE, rental -> {
            rental.getClient().setBookingBlockedUntil(OffsetDateTime.now().plusYears(BLOCK_YEARS));
            events.clientSync(rental);
            events.rating(rental, NOT_RETURNED);
            events.notifyClient(rental, NOT_RETURNED, "Аренды заблокированы",
                    "Оборудование по аренде №" + rental.getId() + " не возвращено. Случай передан менеджеру");
        }, "Клиент заблокирован за невозврат");
    }

    private int each(List<Long> ids, Rental.Status expected, Consumer<Rental> action, String message) {
        int done = 0;
        for (Long id : ids) {
            Rental rental = rentals.getLocked(id);
            if (rental.getStatus() != expected) {
                continue;
            }
            action.accept(rental);
            done++;
            log.atInfo()
                    .addKeyValue("rentalId", rental.getId())
                    .addKeyValue("status", rental.getStatus())
                    .log(message);
        }
        return done;
    }
}
