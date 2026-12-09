package ru.itmo.sharely.core.dto.catalog;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

public final class CatalogDto {

    private CatalogDto() {
    }

    public enum Sort {
        PRICE_ASC, PRICE_DESC, RATING, AVAILABILITY
    }

    public record SearchFilter(
            LocalDate start,
            LocalDate end,
            Long categoryId,
            Long pointId,
            BigDecimal maxRate,
            String text,
            String costClass,
            boolean onlyAvailable,
            Sort sort
    ) {
    }

    public record CategoryItem(
            Long id,
            String name,
            String description,
            long modelCount
    ) {
    }

    public record ModelSummary(
            Long id,
            String name,
            BigDecimal dailyRate,
            String costClass,
            long freeCount,
            BigDecimal avgScore,
            String photoUrl
    ) {
    }

    public record ModelCard(
            Long id,
            String name,
            CategoryRef category,
            String description,
            Map<String, Object> specs,
            String instructionUrl,
            BigDecimal dailyRate,
            BigDecimal baseDeposit,
            String costClass,
            boolean buyoutAllowed,
            BigDecimal avgScore,
            long reviewCount,
            LocalDate start,
            LocalDate end,
            long freeCount,
            List<String> photos,
            List<String> checklist,
            List<PointAvailability> points
    ) {
    }

    public record CategoryRef(Long id, String name) {
    }

    public record PointAvailability(
            Long pointId,
            String name,
            String address,
            String workHours,
            long freeCount
    ) {
    }

    public record DayAvailability(LocalDate date, long freeCount) {
    }

    public record FreeUnit(Long id, String inventoryNumber, Long pointId, String status) {
    }

    public record Review(Long id, int score, String text, OffsetDateTime createdAt) {
    }
}
