package ru.itmo.sharely.common.events;

import org.springframework.http.HttpStatus;
import ru.itmo.sharely.common.ApiException;

public interface EventHandler {

    boolean supports(String type);

    void handle(IncomingEvent event);

    static ApiException rejected(String message) {
        return new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, message);
    }
}
