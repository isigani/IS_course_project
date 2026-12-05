package ru.itmo.sharely.core.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.ActPhotoDto;
import ru.itmo.sharely.core.service.rental.ActPhotoService;

@RestController
@RequestMapping("/api/act-photos")
public class ActPhotoController extends CrudController<Long, ActPhotoDto.Request, ActPhotoDto.Response> {

    public ActPhotoController(ActPhotoService service) {
        super(service);
    }
}
