package ru.itmo.sharely.core.service.fleet;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.fleet.StockNormDto;
import ru.itmo.sharely.core.entity.catalog.EquipmentModel;
import ru.itmo.sharely.core.entity.catalog.PickupPoint;
import ru.itmo.sharely.core.entity.fleet.StockNorm;

@Service
public class StockNormService extends CrudService<StockNorm, StockNorm.Key, StockNormDto.Request, StockNormDto.Response> {

    public StockNormService(EntityRepository repository) {
        super(repository, StockNorm.class, StockNorm::new, StockNormDto.Response::from);
    }

    @Override
    protected void apply(StockNorm stockNorm, StockNormDto.Request request) {
        if (stockNorm.getId() == null) {
            stockNorm.setId(new StockNorm.Key(request.modelId(), request.pointId()));
            stockNorm.setModel(find(EquipmentModel.class, request.modelId()));
            stockNorm.setPoint(find(PickupPoint.class, request.pointId()));
        }
        stockNorm.setMinStock(request.minStock());
    }
}
