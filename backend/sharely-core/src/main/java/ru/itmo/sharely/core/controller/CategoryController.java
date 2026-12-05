package ru.itmo.sharely.core.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.CategoryDto;
import ru.itmo.sharely.core.service.catalog.CategoryService;

@RestController
@RequestMapping("/api/categories")
public class CategoryController extends CrudController<Long, CategoryDto.Request, CategoryDto.Response> {

    public CategoryController(CategoryService service) {
        super(service);
    }
}
