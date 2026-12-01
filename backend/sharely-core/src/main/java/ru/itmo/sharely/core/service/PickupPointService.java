package ru.itmo.sharely.core.service;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.PickupPointDto;
import ru.itmo.sharely.core.entity.PickupPoint;

@Service
public class PickupPointService extends CrudService<PickupPoint, Long, PickupPointDto.Request, PickupPointDto.Response> {

    public PickupPointService(EntityRepository repository) {
        super(repository, PickupPoint.class, PickupPoint::new, PickupPointDto.Response::from);
    }

    @Override
    protected void apply(PickupPoint pickupPoint, PickupPointDto.Request request) {
        pickupPoint.setName(request.name());
        pickupPoint.setAddress(request.address());
        pickupPoint.setWorkHours(request.workHours());
        if (request.active() != null) {
            pickupPoint.setActive(request.active());
        }
    }
}
