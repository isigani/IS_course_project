package ru.itmo.sharely.core.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.EmployeePointDto;
import ru.itmo.sharely.core.entity.EmployeePoint;
import ru.itmo.sharely.core.service.user.EmployeePointService;

@RestController
@RequestMapping("/api/employee-points")
public class EmployeePointController extends CrudController<EmployeePoint.Key, EmployeePointDto.Request, EmployeePointDto.Response> {

    public EmployeePointController(EmployeePointService service) {
        super(service);
    }
}
