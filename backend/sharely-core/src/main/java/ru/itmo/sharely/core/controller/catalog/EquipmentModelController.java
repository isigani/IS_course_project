package ru.itmo.sharely.core.controller.catalog;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.catalog.EquipmentModelDto;
import ru.itmo.sharely.core.service.catalog.EquipmentModelService;

@Tag(name = "CRUD: Модели оборудования", description = "Управление моделями оборудования")
@RestController
@RequestMapping("/api/models")
public class EquipmentModelController extends CrudController<Long, EquipmentModelDto.Request, EquipmentModelDto.Response> {

    public EquipmentModelController(EquipmentModelService service) {
        super(service);
    }
}
