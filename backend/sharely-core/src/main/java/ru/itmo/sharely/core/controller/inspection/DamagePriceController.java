package ru.itmo.sharely.core.controller.inspection;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.inspection.DamagePriceDto;
import ru.itmo.sharely.core.service.inspection.DamagePriceService;

@Tag(name = "CRUD: Прайс повреждений", description = "Справочник стоимости типовых повреждений")
@RestController
@RequestMapping("/api/damage-prices")
public class DamagePriceController extends CrudController<Long, DamagePriceDto.Request, DamagePriceDto.Response> {

    public DamagePriceController(DamagePriceService service) {
        super(service);
    }
}
