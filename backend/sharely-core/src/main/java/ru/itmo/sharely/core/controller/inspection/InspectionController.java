package ru.itmo.sharely.core.controller.inspection;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.inspection.InspectionDto;
import ru.itmo.sharely.core.service.inspection.InspectionService;

@Tag(name = "CRUD: Техосмотры", description = "Справочный CRUD по техосмотрам")
@RestController
@RequestMapping("/api/inspections")
public class InspectionController extends CrudController<Long, InspectionDto.Request, InspectionDto.Response> {

    public InspectionController(InspectionService service) {
        super(service);
    }
}
