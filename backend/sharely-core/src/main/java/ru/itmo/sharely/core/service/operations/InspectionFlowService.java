package ru.itmo.sharely.core.service.operations;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.common.security.CurrentUser;
import ru.itmo.sharely.core.dto.operations.OperationsDto;
import ru.itmo.sharely.core.entity.user.AppUser;
import ru.itmo.sharely.core.entity.user.ClientProfile;
import ru.itmo.sharely.core.entity.inspection.DamageItem;
import ru.itmo.sharely.core.entity.inspection.DamagePrice;
import ru.itmo.sharely.core.entity.fleet.EquipmentUnit;
import ru.itmo.sharely.core.entity.inspection.Inspection;
import ru.itmo.sharely.core.entity.rental.Rental;
import ru.itmo.sharely.core.repository.rental.RentalRepository;
import ru.itmo.sharely.core.service.booking.PricingService;
import ru.itmo.sharely.core.service.booking.RentalEvents;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class InspectionFlowService {

    private static final Map<DamagePrice.Severity, String> RATING_BY_SEVERITY = Map.of(
            DamagePrice.Severity.DIRT, "DIRT",
            DamagePrice.Severity.MINOR, "MINOR_DAMAGE",
            DamagePrice.Severity.MAJOR, "MAJOR_DAMAGE");

    private final RentalRepository rentals;
    private final EntityManager entityManager;
    private final PricingService pricing;
    private final RentalEvents events;
    private final RepairService repairs;

    @Transactional(readOnly = true)
    public List<OperationsDto.RentalCard> queue() {
        return rentals.findByStatusOrderByActualReturnAt(Rental.Status.INSPECTION).stream()
                .map(OperationsDto.RentalCard::from)
                .toList();
    }

    public OperationsDto.InspectionView start(long rentalId) {
        Rental rental = rentals.getLocked(rentalId);
        Inspection inspection = inspectionOf(rental).orElseGet(() -> {
            Inspection created = new Inspection();
            created.setRental(rental);
            created.setTechnician(entityManager.getReference(AppUser.class, CurrentUser.id()));
            entityManager.persist(created);
            entityManager.flush();
            log.atInfo()
                    .addKeyValue("rentalId", rentalId)
                    .addKeyValue("inspectionId", created.getId())
                    .log("Техосмотр начат");
            return created;
        });
        return view(inspection);
    }

    public OperationsDto.InspectionView addDamage(long inspectionId, OperationsDto.DamageRequest request) {
        Inspection inspection = lockOpen(inspectionId);
        DamagePrice price = entityManager.find(DamagePrice.class, request.damagePriceId());
        if (price == null || !price.getActive()) {
            throw ApiException.notFound("DamagePrice", request.damagePriceId());
        }
        DamageItem item = new DamageItem();
        item.setId(new DamageItem.Key(inspectionId, price.getId()));
        item.setInspection(inspection);
        item.setDamagePrice(price);
        item.setQuantity(request.quantity());
        item.setPhotoUrl(request.photoUrl());
        item.setComment(request.comment());
        entityManager.persist(item);
        entityManager.flush();
        entityManager.refresh(item);
        log.atInfo()
                .addKeyValue("inspectionId", inspectionId)
                .addKeyValue("damagePriceId", price.getId())
                .addKeyValue("severity", price.getSeverity())
                .addKeyValue("amount", item.getAmount())
                .log("Зафиксировано повреждение");
        return view(inspection);
    }

    public OperationsDto.Settlement finish(long inspectionId, OperationsDto.FinishRequest request) {
        Inspection inspection = lockOpen(inspectionId);
        Rental rental = inspection.getRental();
        List<DamageItem> damages = damages(inspectionId);
        BigDecimal damageSum = damages.stream().map(DamageItem::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal balance = rental.getDepositAmount().subtract(rental.getPenaltyAmount()).subtract(damageSum);
        BigDecimal refund = balance.max(BigDecimal.ZERO);
        BigDecimal debt = balance.negate().max(BigDecimal.ZERO);

        Inspection.Result result = request.sendToRepair() ? Inspection.Result.REPAIR
                : damages.isEmpty() ? Inspection.Result.OK : Inspection.Result.DAMAGED;
        inspection.setResult(result);
        inspection.setSanitized(true);
        inspection.setComment(request.comment());
        inspection.setFinishedAt(OffsetDateTime.now());
        if (request.sendToRepair()) {
            repairs.fromInspection(inspection, request.comment() != null && !request.comment().isBlank()
                    ? request.comment()
                    : "По результатам техосмотра аренды №" + rental.getId());
        } else {
            rental.getUnit().setStatus(EquipmentUnit.Status.READY);
        }
        rental.setStatus(Rental.Status.CLOSED);
        ClientProfile client = rental.getClient();
        client.setDebt(client.getDebt().add(debt));

        events.refund(rental, refund);
        List<String> ratingEvents = rate(rental, damages);
        events.rentalClosed(rental);
        events.notifyClient(rental, "DEPOSIT_SETTLED", "Результат техосмотра",
                "Аренда №" + rental.getId() + " закрыта. Залог " + rental.getDepositAmount() + " ₽, штраф за просрочку "
                        + rental.getPenaltyAmount() + " ₽, повреждения " + damageSum + " ₽, к возврату " + refund + " ₽"
                        + (debt.signum() > 0 ? ", задолженность " + debt + " ₽" : ""));
        log.atInfo()
                .addKeyValue("rentalId", rental.getId())
                .addKeyValue("inspectionId", inspectionId)
                .addKeyValue("result", result)
                .addKeyValue("refund", refund)
                .addKeyValue("debt", debt)
                .addKeyValue("ratingEvents", ratingEvents)
                .log("Техосмотр завершен, залог рассчитан");
        return new OperationsDto.Settlement(rental.getId(), result, rental.getDepositAmount(),
                rental.getPenaltyAmount(), damageSum, refund, debt, ratingEvents);
    }

    private List<String> rate(Rental rental, List<DamageItem> damages) {
        List<String> sent = new ArrayList<>();
        int overdueDays = pricing.overdueDays(rental, rental.getActualReturnAt());
        if (overdueDays > 0) {
            events.rating(rental, "OVERDUE", overdueDays);
            sent.add("OVERDUE");
        }
        damages.stream()
                .map(d -> RATING_BY_SEVERITY.get(d.getDamagePrice().getSeverity()))
                .distinct()
                .forEach(type -> {
                    events.rating(rental, type);
                    sent.add(type);
                });
        if (sent.isEmpty()) {
            events.rating(rental, "ON_TIME");
            sent.add("ON_TIME");
        }
        return sent;
    }

    private Inspection lockOpen(long inspectionId) {
        Inspection inspection = entityManager.find(Inspection.class, inspectionId, LockModeType.PESSIMISTIC_WRITE);
        if (inspection == null) {
            throw ApiException.notFound("Inspection", inspectionId);
        }
        if (inspection.getFinishedAt() != null) {
            throw ApiException.conflict("Техосмотр уже завершен");
        }
        return inspection;
    }

    private Optional<Inspection> inspectionOf(Rental rental) {
        return entityManager.createQuery("SELECT i FROM Inspection i WHERE i.rental = :rental", Inspection.class)
                .setParameter("rental", rental)
                .getResultStream()
                .findFirst();
    }

    private List<DamageItem> damages(long inspectionId) {
        return entityManager.createQuery("""
                        SELECT d FROM DamageItem d JOIN FETCH d.damagePrice
                        WHERE d.inspection.id = :id ORDER BY d.damagePrice.id""", DamageItem.class)
                .setParameter("id", inspectionId)
                .getResultList();
    }

    private OperationsDto.InspectionView view(Inspection inspection) {
        List<OperationsDto.Damage> damages = damages(inspection.getId()).stream()
                .map(d -> new OperationsDto.Damage(d.getDamagePrice().getId(), d.getDamagePrice().getName(),
                        d.getDamagePrice().getSeverity(), d.getQuantity(), d.getAmount()))
                .toList();
        return new OperationsDto.InspectionView(inspection.getId(), inspection.getRental().getId(),
                inspection.getResult(), inspection.getFinishedAt() != null, damages);
    }
}
