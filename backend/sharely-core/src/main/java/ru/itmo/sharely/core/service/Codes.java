package ru.itmo.sharely.core.service;

import java.security.SecureRandom;

public final class Codes {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int SIX_DIGITS = 1_000_000;

    private Codes() {
    }

    public static String sixDigits() {
        return String.format("%06d", RANDOM.nextInt(SIX_DIGITS));
    }
}
