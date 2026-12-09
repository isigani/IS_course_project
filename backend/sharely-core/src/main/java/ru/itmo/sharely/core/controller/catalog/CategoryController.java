package ru.itmo.sharely.core.controller.catalog;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.catalog.CategoryDto;
import ru.itmo.sharely.core.service.catalog.CategoryService;

@Tag(name = "CRUD: Категории", description = "Управление категориями оборудования")
@RestController
@RequestMapping("/api/categories")
public class CategoryController extends CrudController<Long, CategoryDto.Request, CategoryDto.Response> {

    public CategoryController(CategoryService service) {
        super(service);
    }
}
