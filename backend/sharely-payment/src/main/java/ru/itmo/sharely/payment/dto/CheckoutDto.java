package ru.itmo.sharely.payment.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import ru.itmo.sharely.payment.entity.Payment;

import java.math.BigDecimal;

public final class CheckoutDto {

    private CheckoutDto() {
    }

    public record GatewayInfo(String mode, String publishableKey, String currency) {
    }

    public record Checkout(
            Long paymentId,
            Long rentalId,
            BigDecimal amount,
            String currency,
            Payment.Status status,
            String stripePaymentId,
            String clientSecret,
            String publishableKey
    ) {
    }

    public record TestConfirmRequest(
            @NotNull @Pattern(regexp = "^pm_card_[A-Za-z0-9]+$") String paymentMethod
    ) {
    }

    public record RefundRequest(@NotNull @Positive BigDecimal amount) {
    }
}
