package ru.itmo.sharely.core.service.catalog;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.catalog.ChecklistItemDto;
import ru.itmo.sharely.core.entity.catalog.ChecklistItem;
import ru.itmo.sharely.core.entity.catalog.EquipmentModel;

@Service
public class ChecklistItemService extends CrudService<ChecklistItem, Long, ChecklistItemDto.Request, ChecklistItemDto.Response> {

    public ChecklistItemService(EntityRepository repository) {
        super(repository, ChecklistItem.class, ChecklistItem::new, ChecklistItemDto.Response::from);
    }

    @Override
    protected void apply(ChecklistItem checklistItem, ChecklistItemDto.Request request) {
        checklistItem.setModel(find(EquipmentModel.class, request.modelId()));
        checklistItem.setText(request.text());
        checklistItem.setSortOrder(request.sortOrder());
    }
}
