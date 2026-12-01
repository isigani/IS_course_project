package ru.itmo.sharely.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import ru.itmo.sharely.payment.entity.Payment;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public final class PaymentDto {

    private PaymentDto() {
    }

    public record Request(
            @NotNull Long rentalId,
            @NotNull Payment.Type type,
            @NotNull @Positive BigDecimal amount,
            Payment.Status status,
            Long refundOfId,
            @Size(max = 255) String stripePaymentId,
            @NotBlank @Size(max = 64) String idempotencyKey,
            @Pattern(regexp = "^[0-9]{4}$") String cardLast4
    ) {
    }

    public record Response(
            Long id,
            Long rentalId,
            Payment.Type type,
            BigDecimal amount,
            Payment.Status status,
            Long refundOfId,
            String stripePaymentId,
            String idempotencyKey,
            String cardLast4,
            OffsetDateTime createdAt
    ) {

        public static Response from(Payment payment) {
            return new Response(
                    payment.getId(),
                    payment.getRentalId(),
                    payment.getType(),
                    payment.getAmount(),
                    payment.getStatus(),
                    payment.getRefundOf() != null ? payment.getRefundOf().getId() : null,
                    payment.getStripePaymentId(),
                    payment.getIdempotencyKey(),
                    payment.getCardLast4(),
                    payment.getCreatedAt()
            );
        }
    }
}
