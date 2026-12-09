package ru.itmo.sharely.core.controller.catalog;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.catalog.ChecklistItemDto;
import ru.itmo.sharely.core.service.catalog.ChecklistItemService;

@Tag(name = "CRUD: Чек-лист осмотра", description = "Управление пунктами чек-листа техосмотра")
@RestController
@RequestMapping("/api/checklist-items")
public class ChecklistItemController extends CrudController<Long, ChecklistItemDto.Request, ChecklistItemDto.Response> {

    public ChecklistItemController(ChecklistItemService service) {
        super(service);
    }
}
