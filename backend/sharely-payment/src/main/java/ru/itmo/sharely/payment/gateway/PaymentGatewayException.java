package ru.itmo.sharely.payment.gateway;

import org.springframework.http.HttpStatus;
import ru.itmo.sharely.common.ApiException;

public class PaymentGatewayException extends ApiException {

    public PaymentGatewayException(String message) {
        super(HttpStatus.BAD_GATEWAY, message);
    }
}
