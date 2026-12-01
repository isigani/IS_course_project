package ru.itmo.sharely.rating.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.rating.dto.ReviewDto;
import ru.itmo.sharely.rating.service.ReviewService;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController extends CrudController<Long, ReviewDto.Request, ReviewDto.Response> {

    public ReviewController(ReviewService service) {
        super(service);
    }
}
