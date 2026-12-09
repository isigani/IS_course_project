package ru.itmo.sharely.core.controller.fleet;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.fleet.StockNormDto;
import ru.itmo.sharely.core.entity.fleet.StockNorm;
import ru.itmo.sharely.core.service.fleet.StockNormService;

@Tag(name = "CRUD: Нормы остатков", description = "Минимальные нормы единиц по пунктам")
@RestController
@RequestMapping("/api/stock-norms")
public class StockNormController extends CrudController<StockNorm.Key, StockNormDto.Request, StockNormDto.Response> {

    public StockNormController(StockNormService service) {
        super(service);
    }
}
