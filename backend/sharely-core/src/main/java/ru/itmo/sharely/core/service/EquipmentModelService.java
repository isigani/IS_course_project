package ru.itmo.sharely.core.service;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.EquipmentModelDto;
import ru.itmo.sharely.core.entity.Category;
import ru.itmo.sharely.core.entity.EquipmentModel;

@Service
public class EquipmentModelService extends CrudService<EquipmentModel, Long, EquipmentModelDto.Request, EquipmentModelDto.Response> {

    public EquipmentModelService(EntityRepository repository) {
        super(repository, EquipmentModel.class, EquipmentModel::new, EquipmentModelDto.Response::from);
    }

    @Override
    protected void apply(EquipmentModel equipmentModel, EquipmentModelDto.Request request) {
        equipmentModel.setCategory(find(Category.class, request.categoryId()));
        equipmentModel.setName(request.name());
        equipmentModel.setDescription(request.description());
        equipmentModel.setSpecs(request.specs());
        equipmentModel.setInstructionUrl(request.instructionUrl());
        equipmentModel.setDailyRate(request.dailyRate());
        equipmentModel.setBaseDeposit(request.baseDeposit());
        equipmentModel.setCostClass(request.costClass());
        if (request.buyoutAllowed() != null) {
            equipmentModel.setBuyoutAllowed(request.buyoutAllowed());
        }
        if (request.published() != null) {
            equipmentModel.setPublished(request.published());
        }
    }
}
