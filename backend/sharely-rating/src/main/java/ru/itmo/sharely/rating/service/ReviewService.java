package ru.itmo.sharely.rating.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.rating.dto.RatingDto;
import ru.itmo.sharely.rating.dto.ReviewDto;
import ru.itmo.sharely.rating.entity.Review;
import ru.itmo.sharely.rating.repository.ClientRatingRepository;
import ru.itmo.sharely.rating.repository.ReviewRepository;

import java.util.Objects;

@Slf4j
@Service
public class ReviewService extends CrudService<Review, Long, ReviewDto.Request, ReviewDto.Response> {

    private final ReviewRepository reviews;
    private final ClientRatingRepository clients;
    private final RatingService rating;
    private final RatingSync sync;

    public ReviewService(EntityRepository repository, ReviewRepository reviews, ClientRatingRepository clients,
                         RatingService rating, RatingSync sync) {
        super(repository, Review.class, Review::new, ReviewDto.Response::from);
        this.reviews = reviews;
        this.clients = clients;
        this.rating = rating;
        this.sync = sync;
    }

    @Override
    protected void apply(Review review, ReviewDto.Request request) {
        review.setRentalId(request.rentalId());
        review.setScore(request.score());
        review.setText(request.text());
        setIfPresent(request.hidden(), review::setHidden);
    }

    public ReviewDto.Response leave(RatingDto.LeaveReviewRequest request) {
        Long owner = clients.clientOfRental(request.rentalId()).orElse(null);
        if (!Objects.equals(owner, rating.currentClient())) {
            throw ApiException.notFound("Rental", request.rentalId());
        }

        if (!clients.rentalClosed(request.rentalId())) {
            throw ApiException.conflict("Отзыв можно оставить только после завершения аренды");
        }
        if (reviews.existsByRentalIdAndHiddenFalse(request.rentalId())) {
            throw ApiException.conflict("Отзыв на эту аренду уже оставлен");
        }
        Review review = new Review();
        review.setRentalId(request.rentalId());
        review.setScore(request.score());
        review.setText(request.text());
        Review saved = reviews.saveAndFlush(review);
        log.atInfo()
                .addKeyValue("reviewId", saved.getId())
                .addKeyValue("rentalId", saved.getRentalId())
                .addKeyValue("score", saved.getScore())
                .log("Клиент оставил отзыв");
        sync.review(saved);
        return ReviewDto.Response.from(saved);
    }

    public ReviewDto.Response hide(long reviewId) {
        Review review = find(Review.class, reviewId);
        review.setHidden(true);
        log.atInfo()
                .addKeyValue("reviewId", reviewId)
                .addKeyValue("rentalId", review.getRentalId())
                .log("Отзыв скрыт модератором");
        sync.review(review);
        return ReviewDto.Response.from(review);
    }
}
