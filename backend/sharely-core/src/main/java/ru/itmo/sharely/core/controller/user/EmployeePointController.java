package ru.itmo.sharely.core.controller.user;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.user.EmployeePointDto;
import ru.itmo.sharely.core.entity.user.EmployeePoint;
import ru.itmo.sharely.core.service.user.EmployeePointService;

@Tag(name = "CRUD: Сотрудники пунктов", description = "Привязка сотрудников к пунктам выдачи")
@RestController
@RequestMapping("/api/employee-points")
public class EmployeePointController extends CrudController<EmployeePoint.Key, EmployeePointDto.Request, EmployeePointDto.Response> {

    public EmployeePointController(EmployeePointService service) {
        super(service);
    }
}
