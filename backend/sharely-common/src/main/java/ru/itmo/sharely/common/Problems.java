package ru.itmo.sharely.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

@Slf4j
public final class Problems {

    public static final String UNAUTHORIZED = "Требуется вход в систему";
    public static final String FORBIDDEN = "Недостаточно прав";

    private Problems() {
    }

    public static ProblemDetail of(HttpStatus status, String message) {
        log.atWarn()
                .addKeyValue("status", status.value())
                .addKeyValue("error", status.name())
                .log(message);
        return ProblemDetail.forStatusAndDetail(status, message);
    }
}
