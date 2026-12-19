package ru.itmo.sharely.common;

import jakarta.persistence.PersistenceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.sql.SQLException;
import java.util.List;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ProblemDetail handleApi(ApiException e) {
        return Problems.of(e.getStatus(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException e) {
        List<String> details = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();
        ProblemDetail problem = Problems.of(HttpStatus.BAD_REQUEST, "Ошибка проверки данных");
        problem.setProperty("details", details);
        return problem;
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ProblemDetail handleBadFormat(Exception e) {
        return Problems.of(HttpStatus.BAD_REQUEST, "Некорректный формат запроса");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(AccessDeniedException e) {
        return Problems.of(HttpStatus.FORBIDDEN, Problems.FORBIDDEN);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthentication(AuthenticationException e) {
        return Problems.of(HttpStatus.UNAUTHORIZED, Problems.UNAUTHORIZED);
    }

    @ExceptionHandler({DataAccessException.class, PersistenceException.class})
    public ProblemDetail handleDatabase(RuntimeException e) {
        return Problems.of(databaseStatus(e), Problems.databaseMessage(e));
    }

    static HttpStatus databaseStatus(Throwable e) {
        if (e instanceof DuplicateKeyException) {
            return HttpStatus.CONFLICT;
        }
        String state = sqlState(e);
        if (UNIQUE_VIOLATION.equals(state)) {
            return HttpStatus.CONFLICT;
        }
        if (state != null && (state.startsWith(INTEGRITY_CLASS) || state.startsWith(DATA_CLASS)
                || RAISED_BY_TRIGGER.equals(state))) {
            return HttpStatus.UNPROCESSABLE_ENTITY;
        }
        return HttpStatus.SERVICE_UNAVAILABLE;
    }

    private static final String UNIQUE_VIOLATION = "23505";
    private static final String INTEGRITY_CLASS = "23";
    private static final String DATA_CLASS = "22";
    private static final String RAISED_BY_TRIGGER = "P0001";

    private static String sqlState(Throwable e) {
        for (Throwable t = e; t != null && t.getCause() != t; t = t.getCause()) {
            if (t instanceof SQLException sql && sql.getSQLState() != null) {
                return sql.getSQLState();
            }
        }
        return null;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleOther(Exception e) {
        log.atError()
                .setCause(e)
                .addKeyValue("status", HttpStatus.INTERNAL_SERVER_ERROR.value())
                .addKeyValue("exceptionType", e.getClass().getName())
                .log("Внутренняя ошибка сервера");
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Внутренняя ошибка сервера");
    }
}
