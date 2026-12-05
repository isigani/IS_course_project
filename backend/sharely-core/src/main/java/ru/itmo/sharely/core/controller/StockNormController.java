package ru.itmo.sharely.core.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.StockNormDto;
import ru.itmo.sharely.core.entity.StockNorm;
import ru.itmo.sharely.core.service.fleet.StockNormService;

@RestController
@RequestMapping("/api/stock-norms")
public class StockNormController extends CrudController<StockNorm.Key, StockNormDto.Request, StockNormDto.Response> {

    public StockNormController(StockNormService service) {
        super(service);
    }
}
