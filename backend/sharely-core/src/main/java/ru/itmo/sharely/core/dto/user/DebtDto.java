package ru.itmo.sharely.core.dto.user;

import java.math.BigDecimal;

public final class DebtDto {

    private DebtDto() {
    }

    public record Debt(BigDecimal debt, Long rentalId, boolean paymentPending) {
    }
}
