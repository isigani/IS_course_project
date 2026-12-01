package ru.itmo.sharely.core.service;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.RentalDto;
import ru.itmo.sharely.core.entity.ClientProfile;
import ru.itmo.sharely.core.entity.EquipmentUnit;
import ru.itmo.sharely.core.entity.PickupPoint;
import ru.itmo.sharely.core.entity.Rental;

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
        if (request.discountPercent() != null) {
            rental.setDiscountPercent(request.discountPercent());
        }
        rental.setDepositAmount(request.depositAmount());
        if (request.penaltyAmount() != null) {
            rental.setPenaltyAmount(request.penaltyAmount());
        }
        if (request.status() != null) {
            rental.setStatus(request.status());
        }
        rental.setPickupCode(request.pickupCode());
        rental.setExpiresAt(request.expiresAt());
        rental.setActualReturnAt(request.actualReturnAt());
    }
}
