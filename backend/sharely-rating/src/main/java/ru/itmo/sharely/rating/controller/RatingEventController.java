package ru.itmo.sharely.rating.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.rating.dto.RatingEventDto;
import ru.itmo.sharely.rating.service.RatingEventService;

@RestController
@RequestMapping("/api/rating-events")
public class RatingEventController extends CrudController<Long, RatingEventDto.Request, RatingEventDto.Response> {

    public RatingEventController(RatingEventService service) {
        super(service);
    }
}
