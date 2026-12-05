package ru.itmo.sharely.core.service.user;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.EmployeePointDto;
import ru.itmo.sharely.core.entity.AppUser;
import ru.itmo.sharely.core.entity.EmployeePoint;
import ru.itmo.sharely.core.entity.PickupPoint;

@Service
public class EmployeePointService extends CrudService<EmployeePoint, EmployeePoint.Key, EmployeePointDto.Request, EmployeePointDto.Response> {

    public EmployeePointService(EntityRepository repository) {
        super(repository, EmployeePoint.class, EmployeePoint::new, EmployeePointDto.Response::from);
    }

    @Override
    protected void apply(EmployeePoint employeePoint, EmployeePointDto.Request request) {
        if (employeePoint.getId() == null) {
            employeePoint.setId(new EmployeePoint.Key(request.userId(), request.pointId()));
            employeePoint.setUser(find(AppUser.class, request.userId()));
            employeePoint.setPoint(find(PickupPoint.class, request.pointId()));
        }
    }
}
