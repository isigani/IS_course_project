package ru.itmo.sharely.core.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.ChecklistItemDto;
import ru.itmo.sharely.core.service.catalog.ChecklistItemService;

@RestController
@RequestMapping("/api/checklist-items")
public class ChecklistItemController extends CrudController<Long, ChecklistItemDto.Request, ChecklistItemDto.Response> {

    public ChecklistItemController(ChecklistItemService service) {
        super(service);
    }
}
