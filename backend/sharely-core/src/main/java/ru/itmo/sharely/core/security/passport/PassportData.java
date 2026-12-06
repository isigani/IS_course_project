package ru.itmo.sharely.core.security.passport;

import java.time.LocalDate;

public record PassportData(String series, String number, LocalDate issueDate) {

    private static final char SEPARATOR = '|';

    public static PassportData parse(String plain) {
        String[] parts = plain.split("\\" + SEPARATOR, -1);
        if (parts.length != 3) {
            throw new IllegalArgumentException("Неверный формат паспортных данных");
        }
        return new PassportData(parts[0], parts[1], LocalDate.parse(parts[2]));
    }

    public String serialize() {
        return series + SEPARATOR + number + SEPARATOR + issueDate;
    }

    public String identity() {
        return series + number;
    }

    public String full() {
        return series + " " + number;
    }

    public String masked() {
        return series.substring(0, 2) + "** ***" + number.substring(number.length() - 3);
    }

    @Override
    public String toString() {
        return "PassportData[" + masked() + "]";
    }
}
