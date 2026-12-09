package ru.itmo.sharely.core.controller.fleet;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.fleet.EquipmentUnitDto;
import ru.itmo.sharely.core.service.fleet.EquipmentUnitService;

@Tag(name = "CRUD: Единицы оборудования", description = "Управление экземплярами оборудования")
@RestController
@RequestMapping("/api/units")
public class EquipmentUnitController extends CrudController<Long, EquipmentUnitDto.Request, EquipmentUnitDto.Response> {

    public EquipmentUnitController(EquipmentUnitService service) {
        super(service);
    }
}
