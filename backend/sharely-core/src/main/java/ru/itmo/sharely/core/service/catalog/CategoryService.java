package ru.itmo.sharely.core.service.catalog;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.catalog.CategoryDto;
import ru.itmo.sharely.core.entity.catalog.Category;

@Service
public class CategoryService extends CrudService<Category, Long, CategoryDto.Request, CategoryDto.Response> {

    public CategoryService(EntityRepository repository) {
        super(repository, Category.class, Category::new, CategoryDto.Response::from);
    }

    @Override
    protected void apply(Category category, CategoryDto.Request request) {
        category.setName(request.name());
        category.setDescription(request.description());
    }
}
