package ru.itmo.sharely.core.dto.booking;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ru.itmo.sharely.core.entity.rental.Rental;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public final class BookingDto {

    private BookingDto() {
    }

    public record Request(
            @NotNull Long modelId,
            @NotNull Long pointId,
            @NotNull LocalDate startDate,
            @NotNull LocalDate endDate,
            @NotNull Rental.DeliveryType deliveryType,
            @Size(max = 300) String deliveryAddress
    ) {
    }

    public record Quote(
            long modelId,
            long pointId,
            LocalDate startDate,
            LocalDate endDate,
            int days,
            BigDecimal dailyRate,
            int discountPercent,
            BigDecimal rentAmount,
            BigDecimal depositAmount,
            BigDecimal deliveryCost,
            BigDecimal total,
            int freeUnits
    ) {
    }

    public record Booking(
            long id,
            Rental.Status status,
            long modelId,
            String modelName,
            long pointId,
            String pointName,
            String unitNumber,
            LocalDate startDate,
            LocalDate endDate,
            Rental.DeliveryType deliveryType,
            String deliveryAddress,
            BigDecimal rentAmount,
            int discountPercent,
            BigDecimal depositAmount,
            BigDecimal penaltyAmount,
            String pickupCode,
            OffsetDateTime expiresAt,
            OffsetDateTime createdAt
    ) {

        public static Booking from(Rental rental) {
            return new Booking(rental.getId(), rental.getStatus(), rental.getUnit().getModel().getId(),
                    rental.getUnit().getModel().getName(), rental.getPoint().getId(), rental.getPoint().getName(),
                    rental.getUnit().getInventoryNumber(), rental.getStartDate(), rental.getEndDate(),
                    rental.getDeliveryType(), rental.getDeliveryAddress(), rental.getRentAmount(),
                    rental.getDiscountPercent(), rental.getDepositAmount(), rental.getPenaltyAmount(),
                    rental.getPickupCode(), rental.getExpiresAt(), rental.getCreatedAt());
        }
    }

    public record Created(Booking booking, Quote quote) {
    }

    public record ExtensionRequest(@NotNull LocalDate newEndDate) {
    }

    public record Extension(long rentalId, LocalDate currentEndDate, LocalDate newEndDate, int extraDays,
                            BigDecimal amount, boolean applied) {
    }

    public record BuyoutQuote(long rentalId, BigDecimal price, BigDecimal rentCredit, BigDecimal depositCredit,
                              BigDecimal toPay, BigDecimal toRefund) {
    }

    public record Buyout(long id, long rentalId, String status, BuyoutQuote quote) {
    }

    public record Cancelled(Booking booking, BigDecimal refund, boolean lateCancel) {
    }

    public record CourierReturnRequest(@NotBlank @Size(max = 300) String address) {
    }

    public record CourierReturn(long rentalId, String address, LocalDate endDate, int notifiedStaff) {
    }
}
