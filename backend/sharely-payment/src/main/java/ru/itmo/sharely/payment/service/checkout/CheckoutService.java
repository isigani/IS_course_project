package ru.itmo.sharely.payment.service.checkout;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.common.events.EventHandler;
import ru.itmo.sharely.common.security.CurrentUser;
import ru.itmo.sharely.common.security.Roles;
import ru.itmo.sharely.payment.dto.CheckoutDto;
import ru.itmo.sharely.payment.dto.PaymentDto;
import ru.itmo.sharely.payment.entity.Payment;
import ru.itmo.sharely.payment.gateway.GatewayPayment;
import ru.itmo.sharely.payment.gateway.PaymentGateway;
import ru.itmo.sharely.payment.gateway.StripeProperties;
import ru.itmo.sharely.payment.repository.PaymentRepository;

import java.math.BigDecimal;
import java.util.Objects;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class CheckoutService {

    private final PaymentRepository payments;
    private final PaymentGateway gateway;
    private final StripeProperties stripe;

    @Transactional(readOnly = true)
    public CheckoutDto.GatewayInfo gatewayInfo() {
        return new CheckoutDto.GatewayInfo(gateway.mode(), stripe.publishableKey(), stripe.currency());
    }

    public Payment charge(long rentalId, Payment.Type type, BigDecimal amount, String idempotencyKey) {
        if (type == Payment.Type.REFUND) {
            throw ApiException.badRequest("Возврат оформляется отдельной операцией");
        }
        return payments.findByIdempotencyKey(idempotencyKey).orElseGet(() -> {
            Payment payment = newPayment(rentalId, type, amount, idempotencyKey, null);
            apply(payment, gateway.create(payment));
            log(payment, "Платеж создан");
            return payment;
        });
    }

    public Payment refundRental(long rentalId, Payment.Type ofType, BigDecimal amount, String idempotencyKey) {
        Payment original = payments.findFirstByRentalIdAndTypeAndStatusOrderByIdDesc(
                        rentalId, ofType, Payment.Status.SUCCEEDED)
                .orElseThrow(() -> EventHandler.rejected("У аренды нет оплаченного платежа " + ofType + " для возврата"));
        return refund(original, amount, idempotencyKey);
    }

    public PaymentDto.Response refund(long paymentId, BigDecimal amount, String idempotencyKey) {
        return PaymentDto.Response.from(refund(payments.getRequired(paymentId), amount, idempotencyKey));
    }

    @Transactional(readOnly = true)
    public Page<PaymentDto.Response> mine(Pageable pageable) {
        return payments.findByOwner(CurrentUser.id(), pageable).map(PaymentDto.Response::from);
    }

    public CheckoutDto.Checkout checkout(long paymentId) {
        Payment payment = payable(paymentId);
        GatewayPayment state = payment.getStripePaymentId() == null
                ? gateway.create(payment)
                : gateway.retrieve(payment.getStripePaymentId());
        apply(payment, state);
        if (payment.getStatus() == Payment.Status.SUCCEEDED) {
            throw ApiException.conflict("Платеж уже оплачен");
        }
        return new CheckoutDto.Checkout(payment.getId(), payment.getRentalId(), payment.getAmount(),
                stripe.currency(), payment.getStatus(), payment.getStripePaymentId(), state.clientSecret(),
                stripe.publishableKey());
    }

    public PaymentDto.Response sync(long paymentId) {
        Payment payment = owned(paymentId);
        if (payment.getStripePaymentId() != null && payment.getType() != Payment.Type.REFUND) {
            refresh(payment);
        }
        return PaymentDto.Response.from(payment);
    }

    public PaymentDto.Response confirmWithTestCard(long paymentId, String testPaymentMethod) {
        Payment payment = payable(paymentId);
        if (payment.getStripePaymentId() == null) {
            apply(payment, gateway.create(payment));
        }
        apply(payment, gateway.confirmWithTestCard(payment.getStripePaymentId(), testPaymentMethod));
        log(payment, "Платеж подтвержден тестовой картой");
        return PaymentDto.Response.from(payment);
    }

    public void webhook(String payload, String signature) {
        gateway.paymentFromWebhook(payload, signature)
                .flatMap(payments::findByStripePaymentId)
                .ifPresent(this::refresh);
    }

    private Payment refund(Payment original, BigDecimal amount, String idempotencyKey) {
        return payments.findByIdempotencyKey(idempotencyKey).orElseGet(() -> {
            if (original.getStripePaymentId() == null) {
                throw ApiException.conflict("Платеж не проходил через платежный шлюз");
            }
            Payment refund = newPayment(original.getRentalId(), Payment.Type.REFUND, amount, idempotencyKey,
                    original);
            apply(refund, gateway.refund(refund, original.getStripePaymentId()));
            log(refund, "Возврат оформлен");
            return refund;
        });
    }

    private Payment newPayment(long rentalId, Payment.Type type, BigDecimal amount, String idempotencyKey,
                               Payment refundOf) {
        Payment payment = new Payment();
        payment.setRefundOf(refundOf);
        payment.setRentalId(rentalId);
        payment.setType(type);
        payment.setAmount(amount);
        payment.setIdempotencyKey(idempotencyKey);
        return payments.saveAndFlush(payment);
    }

    private void refresh(Payment payment) {
        Payment.Status before = payment.getStatus();
        apply(payment, gateway.retrieve(payment.getStripePaymentId()));
        if (before != payment.getStatus()) {
            log(payment, "Статус платежа обновлен");
        }
    }

    private Payment payable(long paymentId) {
        Payment payment = owned(paymentId);
        if (payment.getType() == Payment.Type.REFUND) {
            throw ApiException.conflict("Возврат нельзя оплатить");
        }
        if (payment.getStatus() == Payment.Status.SUCCEEDED) {
            throw ApiException.conflict("Платеж уже оплачен");
        }
        return payment;
    }

    private Payment owned(long paymentId) {
        Payment payment = payments.getRequired(paymentId);
        if (CurrentUser.hasAnyRole(Roles.STAFF)) {
            return payment;
        }
        Long owner = payments.findRentalOwner(payment.getRentalId()).orElse(null);
        if (!Objects.equals(owner, CurrentUser.id())) {
            throw ApiException.notFound("Payment", paymentId);
        }
        return payment;
    }

    private static void apply(Payment payment, GatewayPayment state) {
        payment.setStripePaymentId(state.id());
        payment.setStatus(state.status());
        if (state.cardLast4() != null) {
            payment.setCardLast4(state.cardLast4());
        }
    }

    private static void log(Payment payment, String message) {
        log.atInfo()
                .addKeyValue("paymentId", payment.getId())
                .addKeyValue("rentalId", payment.getRentalId())
                .addKeyValue("type", payment.getType())
                .addKeyValue("amount", payment.getAmount())
                .addKeyValue("status", payment.getStatus())
                .addKeyValue("stripePaymentId", payment.getStripePaymentId())
                .log(message);
    }
}
