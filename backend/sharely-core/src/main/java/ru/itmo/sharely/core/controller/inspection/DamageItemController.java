package ru.itmo.sharely.core.controller.inspection;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.inspection.DamageItemDto;
import ru.itmo.sharely.core.entity.inspection.DamageItem;
import ru.itmo.sharely.core.service.inspection.DamageItemService;

@Tag(name = "CRUD: Повреждения в осмотре", description = "Управление зафиксированными повреждениями")
@RestController
@RequestMapping("/api/damage-items")
public class DamageItemController extends CrudController<DamageItem.Key, DamageItemDto.Request, DamageItemDto.Response> {

    public DamageItemController(DamageItemService service) {
        super(service);
    }
}
