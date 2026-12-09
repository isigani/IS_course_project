package ru.itmo.sharely.core.controller.catalog;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.catalog.ModelPhotoDto;
import ru.itmo.sharely.core.service.catalog.ModelPhotoService;

@Tag(name = "CRUD: Фото моделей", description = "Управление фотографиями моделей")
@RestController
@RequestMapping("/api/model-photos")
public class ModelPhotoController extends CrudController<Long, ModelPhotoDto.Request, ModelPhotoDto.Response> {

    public ModelPhotoController(ModelPhotoService service) {
        super(service);
    }
}
