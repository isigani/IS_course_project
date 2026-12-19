package ru.itmo.sharely.core.service.booking;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.core.dto.booking.BookingDto;
import ru.itmo.sharely.core.entity.user.ClientProfile;
import ru.itmo.sharely.core.entity.catalog.EquipmentModel;
import ru.itmo.sharely.core.entity.fleet.EquipmentUnit;
import ru.itmo.sharely.core.entity.catalog.PickupPoint;
import ru.itmo.sharely.core.entity.rental.Rental;
import ru.itmo.sharely.core.entity.user.TrustLevel;
import ru.itmo.sharely.core.repository.rental.RentalRepository;
import ru.itmo.sharely.core.repository.system.RuleRepository;
import ru.itmo.sharely.core.service.Codes;
import ru.itmo.sharely.core.service.catalog.CatalogService;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class BookingService {

    public static final Set<Rental.Status> OPEN_STATUSES = EnumSet.of(
            Rental.Status.AWAITING_PAYMENT, Rental.Status.CONFIRMED, Rental.Status.ACTIVE, Rental.Status.OVERDUE);

    private final ClientRentals clientRentals;
    private final RentalRepository rentals;
    private final CatalogService catalog;
    private final PricingService pricing;
    private final RuleRepository rules;
    private final RentalEvents events;
    private final ApplicationEventPublisher applicationEvents;

    @Transactional(readOnly = true)
    public BookingDto.Quote quote(BookingDto.Request request) {
        return prepare(clientRentals.currentClient(), request).quote();
    }

    public BookingDto.Created create(BookingDto.Request request) {
        ClientProfile client = clientRentals.lockCurrentClient();
        if (rentals.existsByClient_IdAndStatus(client.getId(), Rental.Status.AWAITING_PAYMENT)) {
            throw ApiException.conflict("У вас уже есть неоплаченная бронь: оплатите или отмените ее");
        }
        Draft draft = prepare(client, request);
        if (draft.freeUnits().isEmpty()) {
            throw ApiException.conflict("На эти даты в выбранном пункте нет свободных единиц");
        }
        PricingService.Price price = draft.price();
        Rental rental = new Rental();
        rental.setClient(client);
        rental.setUnit(draft.freeUnits().get(0));
        rental.setPoint(draft.point());
        rental.setStartDate(request.startDate());
        rental.setEndDate(request.endDate());
        rental.setDeliveryType(request.deliveryType());
        rental.setDeliveryAddress(request.deliveryAddress());
        rental.setRentAmount(price.rentAmount());
        rental.setDiscountPercent(price.discountPercent());
        rental.setDepositAmount(price.depositAmount());
        rental.setStatus(Rental.Status.AWAITING_PAYMENT);
        rental.setPickupCode(Codes.sixDigits());
        rental.setExpiresAt(OffsetDateTime.now().plusMinutes(rules.integer(PricingService.HOLD_MINUTES)));
        rentals.saveAndFlush(rental);
        events.requestPayment(rental, RentalEvents.RENT, price.total(), Map.of());
        applicationEvents.publishEvent(new BookingCreated(rental.getId(), rental.getUnit().getModel().getId(),
                rental.getPoint().getId()));
        log.atInfo()
                .addKeyValue("rentalId", rental.getId())
                .addKeyValue("clientId", client.getId())
                .addKeyValue("unitId", rental.getUnit().getId())
                .addKeyValue("startDate", rental.getStartDate())
                .addKeyValue("endDate", rental.getEndDate())
                .addKeyValue("total", price.total())
                .log("Создана бронь");
        return new BookingDto.Created(BookingDto.Booking.from(rental), draft.quote());
    }

    @Transactional(readOnly = true)
    public Page<BookingDto.Booking> mine(Pageable pageable) {
        return rentals.findByClient_IdOrderByIdDesc(clientRentals.currentClient().getId(), pageable).map(BookingDto.Booking::from);
    }

    @Transactional(readOnly = true)
    public BookingDto.Booking get(long rentalId) {
        return BookingDto.Booking.from(clientRentals.owned(rentalId));
    }

    public BookingDto.Cancelled cancel(long rentalId) {
        Rental rental = clientRentals.lockOwned(rentalId);
        OffsetDateTime now = OffsetDateTime.now();
        BigDecimal refund = BigDecimal.ZERO;
        boolean late = false;
        switch (rental.getStatus()) {
            case AWAITING_PAYMENT -> {
                rental.setStatus(Rental.Status.CANCELLED);
                rental.getClient().setBookingBlockedUntil(now.plusMinutes(rules.integer(PricingService.PAUSE_MINUTES)));
                events.clientSync(rental);
            }
            case CONFIRMED -> {
                late = pricing.lateCancel(rental, now);
                BigDecimal paid = rentals.paidRent(rental.getId()).orElse(BigDecimal.ZERO);
                refund = late ? pricing.refundWithDayHeld(paid, rental) : paid;
                rental.setStatus(Rental.Status.CANCELLED);
                events.refund(rental, refund);
                if (late) {
                    events.rating(rental, "LATE_CANCEL");
                }
                events.notifyClient(rental, "BOOKING_CANCELLED", "Бронь отменена",
                        "Бронь №" + rental.getId() + " отменена, к возврату " + refund + " ₽");
            }
            default -> throw ApiException.conflict(
                    "Бронь в статусе " + rental.getStatus() + " отменить нельзя: оформите досрочный возврат в пункте");
        }
        log.atInfo()
                .addKeyValue("rentalId", rental.getId())
                .addKeyValue("refund", refund)
                .addKeyValue("lateCancel", late)
                .log("Бронь отменена клиентом");
        return new BookingDto.Cancelled(BookingDto.Booking.from(rental), refund, late);
    }

    private Draft prepare(ClientProfile client, BookingDto.Request request) {
        checkClient(client);
        EquipmentModel model = catalog.publishedModel(request.modelId());
        PickupPoint point = catalog.activePoint(request.pointId());
        checkDelivery(client, request);
        List<EquipmentUnit> free = catalog.freeUnits(model.getId(), point.getId(),
                request.startDate(), request.endDate());
        TrustLevel level = client.getTrustLevel();
        PricingService.Price price = pricing.price(level, model, request.startDate(), request.endDate(),
                request.deliveryType());
        checkLevel(client, level, model, price.days());
        BookingDto.Quote quote = new BookingDto.Quote(model.getId(), point.getId(), request.startDate(),
                request.endDate(), price.days(), price.dailyRate(), price.discountPercent(), price.rentAmount(),
                price.depositAmount(), price.deliveryCost(), price.total(), free.size());
        return new Draft(point, free, price, quote);
    }

    private void checkClient(ClientProfile client) {
        if (client.getDebt().signum() > 0) {
            throw ApiException.conflict("Новые брони недоступны до погашения задолженности " + client.getDebt() + " ₽");
        }
        OffsetDateTime blockedUntil = client.getBookingBlockedUntil();
        if (blockedUntil != null && blockedUntil.isAfter(OffsetDateTime.now())) {
            throw ApiException.conflict("Новую бронь можно создать после " + blockedUntil);
        }
    }

    private void checkLevel(ClientProfile client, TrustLevel level, EquipmentModel model, int days) {
        if (level.getMaxActiveRentals() == 0) {
            throw ApiException.conflict("Аренда заблокирована: рейтинг доверия ниже " + (level.getMaxRating() + 1));
        }
        if (days > level.getMaxDays()) {
            throw ApiException.conflict("Уровень «" + level.getName() + "» позволяет бронировать не больше "
                    + level.getMaxDays() + " суток");
        }
        if (level.getMaxCostClass() == null || model.getCostClass().compareTo(level.getMaxCostClass()) > 0) {
            throw ApiException.conflict("Модели класса " + model.getCostClass() + " недоступны уровню «"
                    + level.getName() + "»");
        }
        boolean verified = client.getVerification() == ClientProfile.Verification.VERIFIED;
        if (!verified && model.getCostClass() != EquipmentModel.CostClass.A) {
            throw ApiException.conflict("До очной проверки паспорта доступны только модели класса A");
        }
        long open = rentals.countByClient_IdAndStatusIn(client.getId(), OPEN_STATUSES);
        if (open >= level.getMaxActiveRentals()) {
            throw ApiException.conflict("Уровень «" + level.getName() + "» позволяет не больше "
                    + level.getMaxActiveRentals() + " аренд одновременно");
        }
    }

    private static void checkDelivery(ClientProfile client, BookingDto.Request request) {
        boolean courier = request.deliveryType() == Rental.DeliveryType.COURIER;
        boolean hasAddress = request.deliveryAddress() != null && !request.deliveryAddress().isBlank();
        if (courier != hasAddress) {
            throw ApiException.badRequest(courier ? "Укажите адрес доставки" : "Адрес нужен только для доставки");
        }
        if (courier && client.getVerification() != ClientProfile.Verification.VERIFIED) {
            throw ApiException.conflict("До очной проверки паспорта доступен только самовывоз");
        }
    }

    private record Draft(PickupPoint point, List<EquipmentUnit> freeUnits, PricingService.Price price,
                         BookingDto.Quote quote) {
    }
}
