package ru.itmo.sharely.payment.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.payment.dto.CheckoutDto;
import ru.itmo.sharely.payment.dto.PaymentDto;
import ru.itmo.sharely.payment.service.checkout.CheckoutService;

@Validated
@Tag(name = "01. Платежи и Stripe", description = "Оплата через Stripe (тестовый режим / эмулятор), подтверждение тестовой картой, возвраты и webhook")
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class CheckoutController {

    private final CheckoutService checkout;

    @GetMapping("/gateway")
    public CheckoutDto.GatewayInfo gateway() {
        return checkout.gatewayInfo();
    }

    @GetMapping("/my")
    public Page<PaymentDto.Response> mine(Pageable pageable) {
        return checkout.mine(pageable);
    }

    @PostMapping("/{id}/checkout")
    public CheckoutDto.Checkout checkout(@PathVariable long id) {
        return checkout.checkout(id);
    }

    @PostMapping("/{id}/checkout-session")
    public CheckoutDto.Session checkoutSession(@PathVariable long id,
                                               @Valid @RequestBody CheckoutDto.SessionRequest request) {
        return checkout.checkoutSession(id, request.successUrl(), request.cancelUrl());
    }

    @PostMapping("/{id}/sync")
    public PaymentDto.Response sync(@PathVariable long id) {
        return checkout.sync(id);
    }

    @PostMapping("/{id}/test-confirm")
    public PaymentDto.Response confirmWithTestCard(@PathVariable long id,
                                                   @Valid @RequestBody CheckoutDto.TestConfirmRequest request) {
        return checkout.confirmWithTestCard(id, request.paymentMethod());
    }

    @PostMapping("/{id}/refund")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentDto.Response refund(@PathVariable long id,
                                      @RequestHeader("Idempotency-Key") @NotBlank @Size(max = 64) String idempotencyKey,
                                      @Valid @RequestBody CheckoutDto.RefundRequest request) {
        return checkout.refund(id, request.amount(), idempotencyKey);
    }

    @PostMapping("/stripe/webhook")
    public void webhook(@RequestBody String payload, @RequestHeader("Stripe-Signature") String signature) {
        checkout.webhook(payload, signature);
    }
}
