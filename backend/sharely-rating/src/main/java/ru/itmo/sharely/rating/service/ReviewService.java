package ru.itmo.sharely.rating.service;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.rating.dto.ReviewDto;
import ru.itmo.sharely.rating.entity.Review;

@Service
public class ReviewService extends CrudService<Review, Long, ReviewDto.Request, ReviewDto.Response> {

    public ReviewService(EntityRepository repository) {
        super(repository, Review.class, Review::new, ReviewDto.Response::from);
    }

    @Override
    protected void apply(Review review, ReviewDto.Request request) {
        review.setRentalId(request.rentalId());
        review.setScore(request.score());
        review.setText(request.text());
        if (request.hidden() != null) {
            review.setHidden(request.hidden());
        }
    }
}
