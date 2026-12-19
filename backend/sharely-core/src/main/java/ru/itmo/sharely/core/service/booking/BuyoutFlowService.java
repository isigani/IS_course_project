package ru.itmo.sharely.core.service.booking;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.core.dto.booking.BookingDto;
import ru.itmo.sharely.core.entity.rental.Buyout;
import ru.itmo.sharely.core.entity.fleet.EquipmentUnit;
import ru.itmo.sharely.core.entity.rental.Rental;
import ru.itmo.sharely.core.entity.user.TrustLevel;
import ru.itmo.sharely.core.repository.booking.RentalChangesRepository;
import ru.itmo.sharely.core.repository.system.RuleRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class BuyoutFlowService {

    private static final String MAX_RENT_CREDIT = "buyout.max_rent_credit";
    private static final String MIN_LEVEL = "BASIC";

    private final ClientRentals clientRentals;
    private final RentalChangesRepository changes;
    private final RuleRepository rules;
    private final RentalEvents events;
    private final EntityManager entityManager;

    @Transactional(readOnly = true)
    public BookingDto.BuyoutQuote quote(long rentalId) {
        Rental rental = clientRentals.owned(rentalId);
        check(rental);
        return quote(rental);
    }

    public BookingDto.Buyout request(long rentalId) {
        Rental rental = clientRentals.lockOwned(rentalId);
        check(rental);
        BookingDto.BuyoutQuote quote = quote(rental);
        Buyout buyout = buyoutOf(rental).orElseGet(Buyout::new);
        if (buyout.getStatus() == Buyout.Status.PAID) {
            throw ApiException.conflict("Оборудование уже выкуплено");
        }
        if (buyout.getId() != null && buyout.getStatus() == Buyout.Status.PENDING) {
            throw ApiException.conflict("Выкуп уже ожидает оплаты");
        }
        buyout.setRental(rental);
        buyout.setPrice(quote.price());
        buyout.setRentCredit(quote.rentCredit());
        buyout.setDepositCredit(quote.depositCredit());
        buyout.setStatus(Buyout.Status.PENDING);
        entityManager.persist(buyout);
        entityManager.flush();
        if (quote.toPay().signum() > 0) {
            events.requestPayment(rental, RentalEvents.BUYOUT, quote.toPay(), Map.of("buyout_id", buyout.getId()));
        } else {
            complete(buyout);
        }
        log(buyout, "Оформлен выкуп");
        return dto(buyout);
    }

    public BookingDto.Buyout cancel(long rentalId) {
        Rental rental = clientRentals.lockOwned(rentalId);
        Buyout buyout = buyoutOf(rental)
                .filter(b -> b.getStatus() == Buyout.Status.PENDING)
                .orElseThrow(() -> ApiException.conflict("Нет выкупа, ожидающего оплаты"));
        cancelUnpaid(buyout, "Выкуп отменен клиентом");
        return dto(buyout);
    }

    public void cancelPendingForReturn(Rental rental) {
        buyoutOf(rental)
                .filter(b -> b.getStatus() == Buyout.Status.PENDING)
                .ifPresent(buyout -> cancelUnpaid(buyout, "Неоплаченный выкуп отменен при возврате вещи"));
    }

    private void cancelUnpaid(Buyout buyout, String message) {
        Rental rental = buyout.getRental();
        if (changes.buyoutPaid(rental.getId())) {
            throw ApiException.conflict("Выкуп уже оплачен, вещь переходит клиенту — отменить его нельзя");
        }
        buyout.setStatus(Buyout.Status.CANCELLED);
        if (changes.buyoutPaymentInProgress(rental.getId())) {
            events.cancelPayment(rental, RentalEvents.BUYOUT);
        }
        log(buyout, message);
    }

    public boolean completePaid(long buyoutId) {
        Buyout buyout = entityManager.find(Buyout.class, buyoutId, LockModeType.PESSIMISTIC_WRITE);
        if (buyout == null || buyout.getStatus() != Buyout.Status.PENDING) {
            return false;
        }
        Rental rental = buyout.getRental();
        if (rental.getStatus() != Rental.Status.ACTIVE && rental.getStatus() != Rental.Status.OVERDUE) {
            buyout.setStatus(Buyout.Status.CANCELLED);
            events.refund(rental, toPay(buyout), RentalEvents.BUYOUT, Map.of("buyout_id", buyout.getId()));
            log(buyout, "Выкуп отменен: аренда уже завершена, оплата возвращается");
            return false;
        }
        complete(buyout);
        return true;
    }

    public boolean pending(Rental rental) {
        return buyoutOf(rental).filter(b -> b.getStatus() == Buyout.Status.PENDING).isPresent();
    }

    private void complete(Buyout buyout) {
        Rental rental = buyout.getRental();
        buyout.setStatus(Buyout.Status.PAID);
        rental.setStatus(Rental.Status.CLOSED);
        rental.getUnit().setStatus(EquipmentUnit.Status.SOLD);
        BigDecimal toRefund = toRefund(buyout);
        events.refund(rental, toRefund);
        events.rating(rental, "BUYOUT");
        events.rentalClosed(rental);
        events.notifyClient(rental, "BUYOUT_COMPLETED", "Выкуп оформлен",
                "Оборудование по аренде №" + rental.getId() + " теперь ваше"
                        + (toRefund.signum() > 0 ? ", " + toRefund + " ₽ вернутся на карту" : ""));
        log(buyout, "Выкуп завершен");
    }

    private void check(Rental rental) {
        if (rental.getStatus() != Rental.Status.ACTIVE && rental.getStatus() != Rental.Status.OVERDUE) {
            throw ApiException.conflict("Выкупить можно только оборудование, которое сейчас у вас");
        }
        EquipmentUnit unit = rental.getUnit();
        if (!unit.getModel().getBuyoutAllowed() || unit.getBuyoutPrice() == null) {
            throw ApiException.conflict("Для этого оборудования выкуп не предусмотрен");
        }
        TrustLevel level = rental.getClient().getTrustLevel();
        if (level.getMinRating() < minLevel().getMinRating()) {
            throw ApiException.conflict("Выкуп доступен с уровня «" + minLevel().getName() + "»");
        }
    }

    private BookingDto.BuyoutQuote quote(Rental rental) {
        BigDecimal price = rental.getUnit().getBuyoutPrice();
        BigDecimal rentCredit = rental.getRentAmount()
                .min(price.multiply(rules.number(MAX_RENT_CREDIT)).setScale(2, RoundingMode.DOWN));
        BigDecimal depositCredit = rental.getDepositAmount();
        BigDecimal credits = rentCredit.add(depositCredit);
        return new BookingDto.BuyoutQuote(rental.getId(), price, rentCredit, depositCredit,
                price.subtract(credits).max(BigDecimal.ZERO), credits.subtract(price).max(BigDecimal.ZERO));
    }

    private static BigDecimal toPay(Buyout buyout) {
        return buyout.getPrice().subtract(buyout.getRentCredit()).subtract(buyout.getDepositCredit())
                .max(BigDecimal.ZERO);
    }

    private static BigDecimal toRefund(Buyout buyout) {
        return buyout.getRentCredit().add(buyout.getDepositCredit()).subtract(buyout.getPrice())
                .max(BigDecimal.ZERO);
    }

    private TrustLevel minLevel() {
        return entityManager.createQuery("SELECT t FROM TrustLevel t WHERE t.code = :code", TrustLevel.class)
                .setParameter("code", MIN_LEVEL)
                .getSingleResult();
    }

    private Optional<Buyout> buyoutOf(Rental rental) {
        return entityManager.createQuery("SELECT b FROM Buyout b WHERE b.rental = :rental", Buyout.class)
                .setParameter("rental", rental)
                .getResultStream()
                .findFirst();
    }

    private BookingDto.Buyout dto(Buyout buyout) {
        return new BookingDto.Buyout(buyout.getId(), buyout.getRental().getId(), buyout.getStatus().name(),
                new BookingDto.BuyoutQuote(buyout.getRental().getId(), buyout.getPrice(), buyout.getRentCredit(),
                        buyout.getDepositCredit(), toPay(buyout), toRefund(buyout)));
    }

    private static void log(Buyout buyout, String message) {
        log.atInfo()
                .addKeyValue("buyoutId", buyout.getId())
                .addKeyValue("rentalId", buyout.getRental().getId())
                .addKeyValue("price", buyout.getPrice())
                .addKeyValue("status", buyout.getStatus())
                .log(message);
    }
}
