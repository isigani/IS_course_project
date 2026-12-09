package ru.itmo.sharely.core.dto.report;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class ReportDto {

    private ReportDto() {
    }

    public record Period<T>(LocalDate from, LocalDate to, List<T> rows) {
    }

    public record Utilization(long pointId, String pointName, long modelId, String modelName, long units,
                              long rentedDays, BigDecimal utilization) {
    }

    public record Revenue(long categoryId, String categoryName, long payments, BigDecimal received,
                          BigDecimal refunded, BigDecimal net) {
    }

    public record Overdue(long rentalId, String clientName, String clientPhone, String modelName,
                          String inventoryNumber, String pointName, LocalDate endDate, int overdueDays,
                          BigDecimal expectedPenalty) {
    }

    public record Damages(long modelId, String modelName, long inspections, long damaged, BigDecimal damageAmount,
                          long repairs, BigDecimal repairCost) {
    }
}
