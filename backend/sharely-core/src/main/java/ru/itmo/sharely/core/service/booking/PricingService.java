package ru.itmo.sharely.core.service.booking;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.itmo.sharely.core.entity.catalog.EquipmentModel;
import ru.itmo.sharely.core.entity.rental.Rental;
import ru.itmo.sharely.core.entity.user.TrustLevel;
import ru.itmo.sharely.core.repository.system.RuleRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class PricingService {

    public static final String HOLD_MINUTES = "booking.hold_minutes";
    public static final String PAUSE_MINUTES = "booking.pause_minutes";
    public static final String NOT_RETURNED_DAYS = "rental.not_returned_days";

    private static final String DISCOUNT_DAYS_3 = "discount.days_3";
    private static final String DISCOUNT_DAYS_7 = "discount.days_7";
    private static final String DISCOUNT_MAX = "discount.max";
    private static final String DELIVERY_PRICE = "delivery.price";
    private static final String OVERDUE_COEF = "penalty.overdue_coef";
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final Duration FREE_CANCEL_BEFORE = Duration.ofHours(24);
    private static final int MONEY_SCALE = 2;
    private static final int DEPOSIT_ROUNDING = -2;

    private final RuleRepository rules;

    public Price price(TrustLevel level, EquipmentModel model, LocalDate start, LocalDate end,
                       Rental.DeliveryType delivery) {
        int days = (int) ChronoUnit.DAYS.between(start, end) + 1;
        int durationDiscount = days >= 7 ? rules.integer(DISCOUNT_DAYS_7)
                : days >= 3 ? rules.integer(DISCOUNT_DAYS_3) : 0;
        int discount = Math.min(durationDiscount + level.getDiscountPercent(), rules.integer(DISCOUNT_MAX));
        BigDecimal rent = model.getDailyRate()
                .multiply(BigDecimal.valueOf(days))
                .multiply(BigDecimal.valueOf(100L - discount))
                .divide(HUNDRED, MONEY_SCALE, RoundingMode.HALF_UP);
        BigDecimal deposit = model.getBaseDeposit().multiply(level.getDepositCoef())
                .setScale(DEPOSIT_ROUNDING, RoundingMode.HALF_UP)
                .setScale(MONEY_SCALE, RoundingMode.UNNECESSARY);
        BigDecimal deliveryCost = delivery == Rental.DeliveryType.COURIER
                ? money(rules.number(DELIVERY_PRICE)) : money(BigDecimal.ZERO);
        return new Price(days, discount, model.getDailyRate(), rent, deposit, deliveryCost);
    }

    public BigDecimal dayCost(Rental rental) {
        long days = ChronoUnit.DAYS.between(rental.getStartDate(), rental.getEndDate()) + 1;
        return rental.getRentAmount().divide(BigDecimal.valueOf(days), MONEY_SCALE, RoundingMode.HALF_UP);
    }

    public boolean lateCancel(Rental rental, OffsetDateTime now) {
        OffsetDateTime start = rental.getStartDate().atStartOfDay(ZoneId.systemDefault()).toOffsetDateTime();
        return now.plus(FREE_CANCEL_BEFORE).isAfter(start);
    }

    public BigDecimal refundWithDayHeld(BigDecimal paid, Rental rental) {
        return paid.subtract(dayCost(rental)).max(BigDecimal.ZERO);
    }

    public int overdueDays(Rental rental, OffsetDateTime returnedAt) {
        OffsetDateTime deadline = rental.getEndDate().plusDays(1).atStartOfDay(ZoneId.systemDefault())
                .toOffsetDateTime();
        if (!returnedAt.isAfter(deadline)) {
            return 0;
        }
        long minutes = Duration.between(deadline, returnedAt).toMinutes();
        return (int) ((minutes + Duration.ofDays(1).toMinutes() - 1) / Duration.ofDays(1).toMinutes());
    }

    public BigDecimal overduePenalty(Rental rental, int days) {
        return money(rental.getUnit().getModel().getDailyRate()
                .multiply(rules.number(OVERDUE_COEF))
                .multiply(BigDecimal.valueOf(days)));
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    public record Price(int days, int discountPercent, BigDecimal dailyRate, BigDecimal rentAmount,
                        BigDecimal depositAmount, BigDecimal deliveryCost) {

        public BigDecimal total() {
            return rentAmount.add(depositAmount).add(deliveryCost);
        }
    }
}
