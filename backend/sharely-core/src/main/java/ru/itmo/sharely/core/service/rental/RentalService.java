package ru.itmo.sharely.core.service.rental;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.rental.RentalDto;
import ru.itmo.sharely.core.entity.user.ClientProfile;
import ru.itmo.sharely.core.entity.fleet.EquipmentUnit;
import ru.itmo.sharely.core.entity.catalog.PickupPoint;
import ru.itmo.sharely.core.entity.rental.Rental;

@Service
public class RentalService extends CrudService<Rental, Long, RentalDto.Request, RentalDto.Response> {

    public RentalService(EntityRepository repository) {
        super(repository, Rental.class, Rental::new, RentalDto.Response::from);
    }

    @Override
    protected void apply(Rental rental, RentalDto.Request request) {
        rental.setClient(find(ClientProfile.class, request.clientId()));
        rental.setUnit(find(EquipmentUnit.class, request.unitId()));
        rental.setPoint(find(PickupPoint.class, request.pointId()));
        rental.setStartDate(request.startDate());
        rental.setEndDate(request.endDate());
        rental.setDeliveryType(request.deliveryType());
        rental.setDeliveryAddress(request.deliveryAddress());
        rental.setRentAmount(request.rentAmount());
        setIfPresent(request.discountPercent(), rental::setDiscountPercent);
        rental.setDepositAmount(request.depositAmount());
        setIfPresent(request.penaltyAmount(), rental::setPenaltyAmount);
        setIfPresent(request.status(), rental::setStatus);
        rental.setPickupCode(request.pickupCode());
        rental.setExpiresAt(request.expiresAt());
        rental.setActualReturnAt(request.actualReturnAt());
    }
}
