package ru.itmo.sharely.rating.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.rating.dto.ReviewDto;
import ru.itmo.sharely.rating.service.ReviewService;

@Tag(name = "03. CRUD: Отзывы", description = "Справочный CRUD по отзывам")
@RestController
@RequestMapping("/api/reviews")
public class ReviewController extends CrudController<Long, ReviewDto.Request, ReviewDto.Response> {

    public ReviewController(ReviewService service) {
        super(service);
    }
}
