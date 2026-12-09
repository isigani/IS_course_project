package ru.itmo.sharely.core.dto.operations;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ru.itmo.sharely.core.entity.user.ClientProfile;
import ru.itmo.sharely.core.entity.inspection.DamagePrice;
import ru.itmo.sharely.core.entity.inspection.Inspection;
import ru.itmo.sharely.core.entity.rental.Rental;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public final class OperationsDto {

    private OperationsDto() {
    }

    public record RentalCard(
            long id,
            Rental.Status status,
            String clientName,
            String clientPhone,
            ClientProfile.Verification verification,
            String modelName,
            String unitNumber,
            long pointId,
            LocalDate startDate,
            LocalDate endDate,
            BigDecimal depositAmount,
            BigDecimal penaltyAmount,
            OffsetDateTime actualReturnAt
    ) {

        public static RentalCard from(Rental rental) {
            return new RentalCard(rental.getId(), rental.getStatus(), rental.getClient().getUser().getFullName(),
                    rental.getClient().getUser().getPhone(), rental.getClient().getVerification(),
                    rental.getUnit().getModel().getName(), rental.getUnit().getInventoryNumber(),
                    rental.getPoint().getId(), rental.getStartDate(), rental.getEndDate(), rental.getDepositAmount(),
                    rental.getPenaltyAmount(), rental.getActualReturnAt());
        }
    }

    public record IssueRequest(
            @NotNull @Pattern(regexp = "^[0-9]{6}$") String clientCode,
            @NotBlank @Size(max = 2000) String completeness,
            @Size(max = 2000) String comment,
            @Size(max = 20) List<@NotBlank @Size(max = 500) String> photoUrls,
            boolean passportChecked
    ) {
    }

    public record ReturnRequest(
            @NotBlank @Size(max = 2000) String completeness,
            @Size(max = 2000) String comment,
            @Size(max = 20) List<@NotBlank @Size(max = 500) String> photoUrls
    ) {
    }

    public record Handover(RentalCard rental, long actId, int overdueDays, BigDecimal penalty) {
    }

    public record DamageRequest(
            @NotNull Long damagePriceId,
            @NotNull @Min(1) @Max(100) Integer quantity,
            @NotBlank @Size(max = 500) String photoUrl,
            @Size(max = 2000) String comment
    ) {
    }

    public record Damage(long damagePriceId, String name, DamagePrice.Severity severity, int quantity,
                         BigDecimal amount) {
    }

    public record FinishRequest(
            @AssertTrue boolean sanitized,
            boolean sendToRepair,
            @Size(max = 2000) String comment
    ) {
    }

    public record InspectionView(long id, long rentalId, Inspection.Result result, boolean finished,
                                 List<Damage> damages) {
    }

    public record Settlement(
            long rentalId,
            Inspection.Result result,
            BigDecimal deposit,
            BigDecimal penalty,
            BigDecimal damages,
            BigDecimal refund,
            BigDecimal debt,
            List<String> ratingEvents
    ) {
    }
}
