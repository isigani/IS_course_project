package ru.itmo.sharely.core.service.fleet;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.fleet.EquipmentUnitDto;
import ru.itmo.sharely.core.entity.catalog.EquipmentModel;
import ru.itmo.sharely.core.entity.fleet.EquipmentUnit;
import ru.itmo.sharely.core.entity.catalog.PickupPoint;

@Service
public class EquipmentUnitService extends CrudService<EquipmentUnit, Long, EquipmentUnitDto.Request, EquipmentUnitDto.Response> {

    public EquipmentUnitService(EntityRepository repository) {
        super(repository, EquipmentUnit.class, EquipmentUnit::new, EquipmentUnitDto.Response::from);
    }

    @Override
    protected void apply(EquipmentUnit equipmentUnit, EquipmentUnitDto.Request request) {
        equipmentUnit.setModel(find(EquipmentModel.class, request.modelId()));
        equipmentUnit.setInventoryNumber(request.inventoryNumber());
        equipmentUnit.setPoint(find(PickupPoint.class, request.pointId()));
        setIfPresent(request.status(), equipmentUnit::setStatus);
        equipmentUnit.setBuyoutPrice(request.buyoutPrice());
    }
}
