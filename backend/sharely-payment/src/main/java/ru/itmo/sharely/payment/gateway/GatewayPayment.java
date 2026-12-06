package ru.itmo.sharely.payment.gateway;

import ru.itmo.sharely.payment.entity.Payment;

public record GatewayPayment(String id, String clientSecret, Payment.Status status, String cardLast4) {
}
