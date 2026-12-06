package ru.itmo.sharely.payment.service.checkout;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;
import ru.itmo.sharely.common.Problems;
import ru.itmo.sharely.common.events.EventHandler;
import ru.itmo.sharely.common.events.IncomingEvent;
import ru.itmo.sharely.payment.entity.Payment;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class PaymentEventHandler implements EventHandler {

    public static final String CREATE_PAYMENT = "CREATE_PAYMENT";
    public static final String REFUND_PAYMENT = "REFUND_PAYMENT";

    private static final Set<String> TYPES = Set.of(CREATE_PAYMENT, REFUND_PAYMENT);

    private final CheckoutService checkout;

    @Override
    public boolean supports(String type) {
        return TYPES.contains(type);
    }

    @Override
    public void handle(IncomingEvent event) {
        long rentalId = event.number("rental_id");
        try {
            if (CREATE_PAYMENT.equals(event.type())) {
                checkout.charge(rentalId, event.enumValue("type", Payment.Type.class, Payment.Type.RENT),
                        event.decimal("amount"), event.idempotencyKey());
            } else {
                checkout.refundRental(rentalId, event.enumValue("of_type", Payment.Type.class, Payment.Type.RENT),
                        event.decimal("amount"), event.idempotencyKey());
            }
        } catch (DataAccessException e) {
            throw EventHandler.rejected(Problems.databaseMessage(e));
        }
    }
}
