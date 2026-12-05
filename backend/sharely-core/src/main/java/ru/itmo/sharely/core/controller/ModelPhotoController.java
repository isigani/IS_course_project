package ru.itmo.sharely.core.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.ModelPhotoDto;
import ru.itmo.sharely.core.service.catalog.ModelPhotoService;

@RestController
@RequestMapping("/api/model-photos")
public class ModelPhotoController extends CrudController<Long, ModelPhotoDto.Request, ModelPhotoDto.Response> {

    public ModelPhotoController(ModelPhotoService service) {
        super(service);
    }
}
