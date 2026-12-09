package ru.itmo.sharely.core.service.rental;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.rental.HandoverActDto;
import ru.itmo.sharely.core.entity.user.AppUser;
import ru.itmo.sharely.core.entity.rental.HandoverAct;
import ru.itmo.sharely.core.entity.catalog.PickupPoint;
import ru.itmo.sharely.core.entity.rental.Rental;

@Service
public class HandoverActService extends CrudService<HandoverAct, Long, HandoverActDto.Request, HandoverActDto.Response> {

    public HandoverActService(EntityRepository repository) {
        super(repository, HandoverAct.class, HandoverAct::new, HandoverActDto.Response::from);
    }

    @Override
    protected void apply(HandoverAct handoverAct, HandoverActDto.Request request) {
        handoverAct.setRental(find(Rental.class, request.rentalId()));
        handoverAct.setActType(request.actType());
        handoverAct.setEmployee(find(AppUser.class, request.employeeId()));
        handoverAct.setPoint(find(PickupPoint.class, request.pointId()));
        handoverAct.setCompleteness(request.completeness());
        handoverAct.setComment(request.comment());
        handoverAct.setClientConfirmedAt(request.clientConfirmedAt());
    }
}
