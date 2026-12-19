package ru.itmo.sharely.core.service.booking;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.core.dto.booking.BookingDto;
import ru.itmo.sharely.core.entity.rental.Rental;
import ru.itmo.sharely.core.entity.user.TrustLevel;
import ru.itmo.sharely.core.repository.booking.RentalChangesRepository;
import ru.itmo.sharely.core.repository.rental.RentalRepository;
import ru.itmo.sharely.core.repository.system.RuleRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Map;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class ExtensionService {

    private final ClientRentals clientRentals;
    private final RentalRepository rentals;
    private final RentalChangesRepository changes;
    private final PricingService pricing;
    private final RuleRepository rules;
    private final RentalEvents events;

    @Transactional(readOnly = true)
    public BookingDto.Extension quote(long rentalId, LocalDate newEndDate) {
        return plan(clientRentals.owned(rentalId), newEndDate).toDto(false);
    }

    public BookingDto.Extension request(long rentalId, LocalDate newEndDate) {
        Rental rental = clientRentals.lockOwned(rentalId);
        Plan plan = plan(rental, newEndDate);
        if (changes.extensionPending(rentalId, rules.integer(PricingService.HOLD_MINUTES))) {
            throw ApiException.conflict("Продление уже ожидает оплаты");
        }
        if (plan.amount().signum() == 0) {
            apply(rental, newEndDate, BigDecimal.ZERO);
            return plan.toDto(true);
        }
        events.requestPayment(rental, RentalEvents.EXTENSION, plan.amount(),
                Map.of("end_date", newEndDate.toString()));
        return plan.toDto(false);
    }

    public boolean applyPaid(RentalChangesRepository.PaidExtension paid) {
        Rental rental = rentals.getLocked(paid.rentalId());
        String reason;
        if (paid.expired()) {
            reason = "оплата пришла после того, как истекло время на оплату продления";
        } else if (!paid.endDate().isAfter(rental.getEndDate())) {
            reason = "аренда уже продлена до " + rental.getEndDate() + " другим запросом";
        } else if (rental.getStatus() != Rental.Status.ACTIVE || rental.getEndDate().isBefore(LocalDate.now())) {
            reason = "аренда уже не активна";
        } else if (changes.unitBusy(rental.getUnit().getId(), rental.getId(), rental.getStartDate(), paid.endDate())) {
            reason = "эти даты уже заняты";
        } else {
            apply(rental, paid.endDate(), paid.amount());
            changes.extensionResult(paid.eventId(), rental.getId(), "APPLIED");
            return true;
        }
        changes.extensionResult(paid.eventId(), rental.getId(), "REFUNDED");

        events.refund(rental, paid.amount(), RentalEvents.EXTENSION,
                Map.of("extension_event", paid.eventId(), "of_key", "outbox-" + paid.eventId()));
        events.notifyClient(rental, "EXTENSION_REFUNDED", "Продление не выполнено",
                "Аренду №" + rental.getId() + " не удалось продлить: " + reason + ". "
                        + paid.amount() + " ₽ вернутся на карту");
        return false;
    }

    public void expireUnpaid(RentalChangesRepository.ExpiredExtension expired) {
        Rental rental = rentals.getLocked(expired.rentalId());
        changes.extensionResult(expired.eventId(), rental.getId(), "EXPIRED");
        events.cancelPayment(rental, RentalEvents.EXTENSION, "outbox-" + expired.eventId());
    }

    private void apply(Rental rental, LocalDate newEndDate, BigDecimal amount) {
        LocalDate previous = rental.getEndDate();
        rental.setEndDate(newEndDate);
        rental.setRentAmount(rental.getRentAmount().add(amount));
        rentals.flush();
        events.notifyClient(rental, "RENTAL_EXTENDED", "Аренда продлена",
                "Аренда №" + rental.getId() + " продлена до " + newEndDate);
        log.atInfo()
                .addKeyValue("rentalId", rental.getId())
                .addKeyValue("previousEndDate", previous)
                .addKeyValue("endDate", newEndDate)
                .addKeyValue("amount", amount)
                .log("Аренда продлена");
    }

    private Plan plan(Rental rental, LocalDate newEndDate) {
        if (rental.getStatus() != Rental.Status.ACTIVE) {
            throw ApiException.conflict("Продлить можно только активную аренду");
        }
        if (!newEndDate.isAfter(rental.getEndDate())) {
            throw ApiException.badRequest("Новая дата окончания должна быть позже " + rental.getEndDate());
        }
        TrustLevel level = rental.getClient().getTrustLevel();
        long days = ChronoUnit.DAYS.between(rental.getStartDate(), newEndDate) + 1;
        if (days > level.getMaxDays()) {
            throw ApiException.conflict("Уровень «" + level.getName() + "» позволяет аренду не дольше "
                    + level.getMaxDays() + " суток");
        }
        if (changes.unitBusy(rental.getUnit().getId(), rental.getId(), rental.getStartDate(), newEndDate)) {
            throw ApiException.conflict("Единица уже забронирована на эти даты, продление невозможно");
        }
        BigDecimal newRent = pricing.price(level, rental.getUnit().getModel(), rental.getStartDate(), newEndDate,
                rental.getDeliveryType()).rentAmount();
        return new Plan(rental, newEndDate, newRent.subtract(rental.getRentAmount()).max(BigDecimal.ZERO));
    }

    private record Plan(Rental rental, LocalDate newEndDate, BigDecimal amount) {

        BookingDto.Extension toDto(boolean applied) {
            return new BookingDto.Extension(rental.getId(), rental.getEndDate(), newEndDate,
                    (int) ChronoUnit.DAYS.between(rental.getEndDate(), newEndDate), amount, applied);
        }
    }
}
