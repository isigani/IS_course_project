package ru.itmo.sharely.core.controller.rental;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.rental.ActPhotoDto;
import ru.itmo.sharely.core.service.rental.ActPhotoService;

@Tag(name = "CRUD: Фото актов", description = "Управление фотографиями актов выдачи/приёма")
@RestController
@RequestMapping("/api/act-photos")
public class ActPhotoController extends CrudController<Long, ActPhotoDto.Request, ActPhotoDto.Response> {

    public ActPhotoController(ActPhotoService service) {
        super(service);
    }
}
