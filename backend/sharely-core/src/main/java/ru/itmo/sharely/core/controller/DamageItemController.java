package ru.itmo.sharely.core.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.DamageItemDto;
import ru.itmo.sharely.core.entity.DamageItem;
import ru.itmo.sharely.core.service.inspection.DamageItemService;

@RestController
@RequestMapping("/api/damage-items")
public class DamageItemController extends CrudController<DamageItem.Key, DamageItemDto.Request, DamageItemDto.Response> {

    public DamageItemController(DamageItemService service) {
        super(service);
    }
}
