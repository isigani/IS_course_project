package ru.itmo.sharely.core.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.EquipmentUnitDto;
import ru.itmo.sharely.core.service.fleet.EquipmentUnitService;

@RestController
@RequestMapping("/api/units")
public class EquipmentUnitController extends CrudController<Long, EquipmentUnitDto.Request, EquipmentUnitDto.Response> {

    public EquipmentUnitController(EquipmentUnitService service) {
        super(service);
    }
}
