package ru.itmo.sharely.core.service.booking;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.core.dto.booking.BookingDto;
import ru.itmo.sharely.core.entity.rental.Rental;
import ru.itmo.sharely.core.repository.booking.RentalChangesRepository;
import ru.itmo.sharely.core.repository.user.StaffRepository;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class CourierReturnService {

    private final ClientRentals clientRentals;
    private final RentalChangesRepository changes;
    private final StaffRepository staff;
    private final BuyoutFlowService buyouts;
    private final RentalEvents events;

    public BookingDto.CourierReturn request(long rentalId, String address) {
        Rental rental = clientRentals.lockOwned(rentalId);
        if (rental.getStatus() != Rental.Status.ACTIVE && rental.getStatus() != Rental.Status.OVERDUE) {
            throw ApiException.conflict("Курьер забирает только выданное оборудование, текущий статус "
                    + rental.getStatus());
        }
        if (buyouts.pending(rental)) {
            throw ApiException.conflict("Вы оформляете выкуп: отмените его, чтобы вернуть оборудование");
        }
        if (changes.courierReturnRequested(rental.getId())) {
            throw ApiException.conflict("Возврат курьером по аренде №" + rental.getId() + " уже оформлен");
        }
        List<Long> recipients = staff.employeesAt(rental.getPoint().getId());
        if (recipients.isEmpty()) {
            recipients = staff.managers();
        }
        String place = address.strip();
        events.notifyUsers(recipients, rental, "COURIER_RETURN", "Возврат курьером",
                "Клиент оформил возврат по аренде №" + rental.getId() + " (" + rental.getUnit().getInventoryNumber()
                        + "). Забрать по адресу: " + place + ". Прием оформляется актом возврата в пункте",
                Map.of("address", place));
        events.notifyClient(rental, "COURIER_RETURN_ACCEPTED", "Курьер заберет оборудование",
                "Заявка на возврат по аренде №" + rental.getId() + " принята, курьер свяжется с вами. "
                        + "Аренда закрывается после приема оборудования в пункте");
        log.atInfo()
                .addKeyValue("rentalId", rental.getId())
                .addKeyValue("pointId", rental.getPoint().getId())
                .addKeyValue("notifiedStaff", recipients.size())
                .log("Оформлен возврат курьером");
        return new BookingDto.CourierReturn(rental.getId(), place, rental.getEndDate(), recipients.size());
    }
}
