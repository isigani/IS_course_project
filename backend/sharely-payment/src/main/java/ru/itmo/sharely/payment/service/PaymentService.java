package ru.itmo.sharely.payment.service;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.payment.dto.PaymentDto;
import ru.itmo.sharely.payment.entity.Payment;

@Service
public class PaymentService extends CrudService<Payment, Long, PaymentDto.Request, PaymentDto.Response> {

    public PaymentService(EntityRepository repository) {
        super(repository, Payment.class, Payment::new, PaymentDto.Response::from);
    }

    @Override
    protected void apply(Payment payment, PaymentDto.Request request) {
        payment.setRentalId(request.rentalId());
        payment.setType(request.type());
        payment.setAmount(request.amount());
        setIfPresent(request.status(), payment::setStatus);
        payment.setRefundOf(findOrNull(Payment.class, request.refundOfId()));
        payment.setStripePaymentId(request.stripePaymentId());
        payment.setIdempotencyKey(request.idempotencyKey());
        payment.setCardLast4(request.cardLast4());
    }
}
