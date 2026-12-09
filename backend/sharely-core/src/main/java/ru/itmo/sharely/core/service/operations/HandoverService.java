package ru.itmo.sharely.core.service.operations;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.operations.OperationsDto;
import ru.itmo.sharely.core.entity.rental.ActPhoto;
import ru.itmo.sharely.core.entity.user.AppUser;
import ru.itmo.sharely.core.entity.user.ClientProfile;
import ru.itmo.sharely.core.entity.fleet.EquipmentUnit;
import ru.itmo.sharely.core.entity.rental.HandoverAct;
import ru.itmo.sharely.core.entity.rental.Rental;
import ru.itmo.sharely.core.repository.rental.RentalRepository;
import ru.itmo.sharely.core.service.booking.BuyoutFlowService;
import ru.itmo.sharely.core.service.booking.PricingService;
import ru.itmo.sharely.core.service.booking.RentalEvents;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.EnumSet;
import java.util.List;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class HandoverService {

    public static final EnumSet<Rental.Status> AT_POINT = EnumSet.of(
            Rental.Status.CONFIRMED, Rental.Status.ACTIVE, Rental.Status.OVERDUE);

    private final RentalRepository rentals;
    private final EntityRepository repository;
    private final PricingService pricing;
    private final RentalEvents events;
    private final BuyoutFlowService buyouts;
    private final PointStaff pointStaff;

    @Transactional(readOnly = true)
    public List<OperationsDto.RentalCard> findByCode(String code) {
        return rentals.findByPickupCodeAndStatusInOrderByStartDate(code, AT_POINT).stream()
                .map(OperationsDto.RentalCard::from)
                .toList();
    }

    public OperationsDto.Handover issue(long rentalId, OperationsDto.IssueRequest request) {
        Rental rental = rentals.getLocked(rentalId);
        AppUser employee = pointStaff.currentAt(rental.getPoint(), "аренда №" + rental.getId());
        if (rental.getStatus() != Rental.Status.CONFIRMED) {
            throw ApiException.conflict("Выдать можно только оплаченную бронь, текущий статус " + rental.getStatus());
        }
        if (rental.getStartDate().isAfter(LocalDate.now())) {
            throw ApiException.conflict("Выдача возможна с " + rental.getStartDate());
        }
        if (!rental.getPickupCode().equals(request.clientCode())) {
            throw ApiException.badRequest("Неверный код клиента");
        }
        EquipmentUnit unit = rental.getUnit();
        if (unit.getStatus() != EquipmentUnit.Status.READY) {
            throw ApiException.conflict("Единица " + unit.getInventoryNumber() + " не готова к выдаче: " + unit.getStatus());
        }
        verifyClient(rental.getClient(), employee, request.passportChecked());
        HandoverAct act = act(rental, employee, HandoverAct.Type.ISSUE, request.completeness(), request.comment(),
                request.photoUrls());
        rental.setStatus(Rental.Status.ACTIVE);
        unit.setStatus(EquipmentUnit.Status.RENTED);
        events.notifyClient(rental, "RENTAL_ISSUED", "Оборудование выдано",
                "Аренда №" + rental.getId() + " началась. Верните оборудование до конца дня " + rental.getEndDate());
        log(rental, act, "Оборудование выдано");
        return new OperationsDto.Handover(OperationsDto.RentalCard.from(rental), act.getId(), 0, BigDecimal.ZERO);
    }

    public OperationsDto.Handover accept(long rentalId, OperationsDto.ReturnRequest request) {
        Rental rental = rentals.getLocked(rentalId);
        AppUser employee = pointStaff.currentAt(rental.getPoint(), "аренда №" + rental.getId());
        if (rental.getStatus() != Rental.Status.ACTIVE && rental.getStatus() != Rental.Status.OVERDUE) {
            throw ApiException.conflict("Принять можно только выданное оборудование, текущий статус "
                    + rental.getStatus());
        }
        if (buyouts.pending(rental)) {
            throw ApiException.conflict("Клиент оформляет выкуп: дождитесь оплаты или попросите отменить выкуп");
        }
        HandoverAct act = act(rental, employee, HandoverAct.Type.RETURN, request.completeness(), request.comment(),
                request.photoUrls());
        OffsetDateTime now = OffsetDateTime.now();
        int overdueDays = pricing.overdueDays(rental, now);
        BigDecimal penalty = pricing.overduePenalty(rental, overdueDays);
        rental.setPenaltyAmount(penalty);
        rental.setActualReturnAt(now);
        rental.setStatus(Rental.Status.INSPECTION);
        rental.getUnit().setStatus(EquipmentUnit.Status.INSPECTION);
        events.notifyClient(rental, "RETURN_ACCEPTED", "Оборудование принято",
                "Аренда №" + rental.getId() + ": оборудование принято" + (overdueDays > 0
                        ? ", просрочка " + overdueDays + " сут., штраф " + penalty + " ₽" : "")
                        + ". Залог будет рассчитан в течение 24 часов");
        log(rental, act, "Оборудование принято");
        return new OperationsDto.Handover(OperationsDto.RentalCard.from(rental), act.getId(), overdueDays, penalty);
    }

    private static void verifyClient(ClientProfile client, AppUser employee, boolean passportChecked) {
        if (client.getVerification() == ClientProfile.Verification.VERIFIED) {
            return;
        }
        if (client.getPassportHash() == null) {
            throw ApiException.conflict("Клиент не указал паспортные данные в профиле");
        }
        if (!passportChecked) {
            throw ApiException.conflict("Перед первой выдачей сверьте паспорт клиента с профилем");
        }
        client.setVerification(ClientProfile.Verification.VERIFIED);
        client.setVerifiedBy(employee);
        client.setVerifiedAt(OffsetDateTime.now());
    }

    private HandoverAct act(Rental rental, AppUser employee, HandoverAct.Type type, String completeness,
                            String comment, List<String> photoUrls) {
        HandoverAct act = new HandoverAct();
        act.setRental(rental);
        act.setActType(type);
        act.setEmployee(employee);
        act.setPoint(rental.getPoint());
        act.setCompleteness(completeness);
        act.setComment(comment);
        if (type == HandoverAct.Type.ISSUE) {
            act.setClientConfirmedAt(OffsetDateTime.now());
        }
        repository.save(act);
        if (photoUrls != null) {
            photoUrls.forEach(url -> {
                ActPhoto photo = new ActPhoto();
                photo.setAct(act);
                photo.setUrl(url);
                repository.save(photo);
            });
        }
        return act;
    }

    private static void log(Rental rental, HandoverAct act, String message) {
        log.atInfo()
                .addKeyValue("rentalId", rental.getId())
                .addKeyValue("actId", act.getId())
                .addKeyValue("actType", act.getActType())
                .addKeyValue("status", rental.getStatus())
                .addKeyValue("penalty", rental.getPenaltyAmount())
                .log(message);
    }
}
