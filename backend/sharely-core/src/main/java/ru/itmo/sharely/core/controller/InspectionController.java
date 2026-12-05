package ru.itmo.sharely.core.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.InspectionDto;
import ru.itmo.sharely.core.service.inspection.InspectionService;

@RestController
@RequestMapping("/api/inspections")
public class InspectionController extends CrudController<Long, InspectionDto.Request, InspectionDto.Response> {

    public InspectionController(InspectionService service) {
        super(service);
    }
}
