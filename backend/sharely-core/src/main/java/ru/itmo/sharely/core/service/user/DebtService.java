package ru.itmo.sharely.core.service.user;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.core.dto.user.DebtDto;
import ru.itmo.sharely.core.entity.rental.Rental;
import ru.itmo.sharely.core.entity.user.ClientProfile;
import ru.itmo.sharely.core.repository.booking.DebtRepository;
import ru.itmo.sharely.core.repository.rental.RentalRepository;
import ru.itmo.sharely.core.repository.system.RuleRepository;
import ru.itmo.sharely.core.repository.user.ClientProfileRepository;
import ru.itmo.sharely.core.service.booking.ClientRentals;
import ru.itmo.sharely.core.service.booking.PricingService;
import ru.itmo.sharely.core.service.booking.RentalEvents;

import java.math.BigDecimal;
import java.util.Map;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class DebtService {

    public static final String DEBT = "DEBT";

    private final ClientRentals clientRentals;
    private final ClientProfileRepository clients;
    private final RentalRepository rentals;
    private final DebtRepository debts;
    private final RuleRepository rules;
    private final RentalEvents events;

    @Transactional(readOnly = true)
    public DebtDto.Debt mine() {
        ClientProfile client = clientRentals.currentClient();
        Long pending = debts.pendingPaymentRental(client.getId(), holdMinutes()).orElse(null);
        return new DebtDto.Debt(client.getDebt(), pending, pending != null);
    }

    public DebtDto.Debt pay() {
        ClientProfile client = clientRentals.lockCurrentClient();
        if (client.getDebt().signum() <= 0) {
            throw ApiException.conflict("Задолженности нет");
        }
        Long pending = debts.pendingPaymentRental(client.getId(), holdMinutes()).orElse(null);
        if (pending != null) {
            return new DebtDto.Debt(client.getDebt(), pending, true);
        }
        long rentalId = debts.debtRental(client.getId())
                .orElseThrow(() -> ApiException.conflict("Не найдена аренда, по которой возникла задолженность"));
        Rental rental = rentals.getLocked(rentalId);
        events.requestPayment(rental, DEBT, client.getDebt(), Map.of("client_id", client.getId()));
        return new DebtDto.Debt(client.getDebt(), rentalId, true);
    }

    public void settle(DebtRepository.PaidDebt paid) {
        Rental rental = rentals.getLocked(paid.rentalId());
        ClientProfile client = clients.lockByUserId(rental.getClient().getUser().getId())
                .orElseThrow(() -> ApiException.notFound("ClientProfile", rental.getClient().getId()));
        BigDecimal applied = paid.amount().min(client.getDebt()).max(BigDecimal.ZERO);
        BigDecimal excess = paid.amount().subtract(applied);
        client.setDebt(client.getDebt().subtract(applied));
        debts.settled(paid.paymentId(), client.getId(), applied, excess);
        if (excess.signum() > 0) {
            events.refund(rental, excess, DEBT, Map.of("debt_payment", paid.paymentId(), "of_key", paid.idempotencyKey()));
        }
        events.notifyClient(rental, "DEBT_PAID", "Задолженность погашена",
                "Зачтено " + applied + " ₽" + (excess.signum() > 0 ? ", " + excess + " ₽ вернутся на карту" : "")
                        + ". Остаток задолженности: " + client.getDebt() + " ₽");
        log.atInfo()
                .addKeyValue("clientId", client.getId())
                .addKeyValue("paymentId", paid.paymentId())
                .addKeyValue("applied", applied)
                .addKeyValue("refunded", excess)
                .addKeyValue("debt", client.getDebt())
                .log("Оплата задолженности зачтена");
    }

    private int holdMinutes() {
        return rules.integer(PricingService.HOLD_MINUTES);
    }
}
