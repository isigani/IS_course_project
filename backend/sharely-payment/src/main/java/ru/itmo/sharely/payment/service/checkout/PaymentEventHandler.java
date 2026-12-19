package ru.itmo.sharely.payment.service.checkout;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;
import ru.itmo.sharely.common.Problems;
import ru.itmo.sharely.common.events.EventHandler;
import ru.itmo.sharely.common.events.IncomingEvent;
import ru.itmo.sharely.payment.entity.Payment;
import ru.itmo.sharely.payment.repository.RentalOwnerRepository;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class PaymentEventHandler implements EventHandler {

    public static final String CREATE_PAYMENT = "CREATE_PAYMENT";
    public static final String REFUND_PAYMENT = "REFUND_PAYMENT";

    public static final String CANCEL_PAYMENT = "CANCEL_PAYMENT";
    private static final Set<String> TYPES = Set.of(CREATE_PAYMENT, REFUND_PAYMENT, CANCEL_PAYMENT);

    private final CheckoutService checkout;
    private final RentalOwnerRepository owners;

    @Override
    public boolean supports(String type) {
        return TYPES.contains(type);
    }

    @Override
    public void handle(IncomingEvent event) {
        long rentalId = event.number("rental_id");
        long userId = event.number("user_id", -1);
        if (userId > 0) {

            owners.remember(rentalId, userId);
        } else if (!owners.known(rentalId)) {

            throw EventHandler.rejected("Аренда не найдена: " + rentalId);
        }
        try {
            if (CANCEL_PAYMENT.equals(event.type())) {
                String key = event.text("idempotency_key", null);
                if (key != null) {
                    checkout.cancelPending(key);
                } else {
                    checkout.cancelPending(rentalId, event.enumValue("type", Payment.Type.class, Payment.Type.BUYOUT));
                }
            } else if (CREATE_PAYMENT.equals(event.type())) {
                checkout.charge(rentalId, event.enumValue("type", Payment.Type.class, Payment.Type.RENT),
                        event.decimal("amount"), event.idempotencyKey());
            } else if (event.payload().get("of_key") != null) {

                checkout.refundByKey(event.text("of_key"), event.decimal("amount"), event.idempotencyKey());
            } else {
                checkout.refundRental(rentalId, event.enumValue("of_type", Payment.Type.class, Payment.Type.RENT),
                        event.decimal("amount"), event.idempotencyKey());
            }
        } catch (DataAccessException e) {
            throw EventHandler.rejected(Problems.databaseMessage(e));
        }
    }
}
