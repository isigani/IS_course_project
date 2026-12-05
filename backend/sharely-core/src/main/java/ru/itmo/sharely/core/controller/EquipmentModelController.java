package ru.itmo.sharely.core.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.EquipmentModelDto;
import ru.itmo.sharely.core.service.catalog.EquipmentModelService;

@RestController
@RequestMapping("/api/models")
public class EquipmentModelController extends CrudController<Long, EquipmentModelDto.Request, EquipmentModelDto.Response> {

    public EquipmentModelController(EquipmentModelService service) {
        super(service);
    }
}
