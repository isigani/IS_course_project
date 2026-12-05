package ru.itmo.sharely.core.integration;

public class EventRejectedException extends RuntimeException {

    public EventRejectedException(String message, Throwable cause) {
        super(message, cause);
    }
}
