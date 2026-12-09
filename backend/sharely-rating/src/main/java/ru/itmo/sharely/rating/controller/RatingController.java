package ru.itmo.sharely.rating.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.rating.dto.RatingDto;
import ru.itmo.sharely.rating.dto.RatingEventDto;
import ru.itmo.sharely.rating.dto.ReviewDto;
import ru.itmo.sharely.rating.service.RatingService;
import ru.itmo.sharely.rating.service.ReviewService;

@Tag(name = "01. Рейтинг и отзывы", description = "Просмотр рейтинга, уровней доверия, ручная корректировка и отзывы")
@RestController
@RequestMapping("/api/rating")
@RequiredArgsConstructor
public class RatingController {

    private final RatingService rating;
    private final ReviewService reviews;

    @GetMapping("/me")
    public RatingDto.Summary mySummary() {
        return rating.mySummary();
    }

    @GetMapping("/me/history")
    public Page<RatingEventDto.Response> myHistory(Pageable pageable) {
        return rating.myHistory(pageable);
    }

    @GetMapping("/clients/{clientId}")
    public RatingDto.Summary summary(@PathVariable long clientId) {
        return rating.summary(clientId);
    }

    @GetMapping("/clients/{clientId}/history")
    public Page<RatingEventDto.Response> history(@PathVariable long clientId, Pageable pageable) {
        return rating.history(clientId, pageable);
    }

    @PostMapping("/clients/{clientId}/adjust")
    @ResponseStatus(HttpStatus.CREATED)
    public RatingEventDto.Response adjust(@PathVariable long clientId,
                                          @Valid @RequestBody RatingDto.AdjustRequest request) {
        return rating.adjust(clientId, request.delta(), request.comment());
    }

    @PostMapping("/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewDto.Response leaveReview(@Valid @RequestBody RatingDto.LeaveReviewRequest request) {
        return reviews.leave(request);
    }

    @PostMapping("/reviews/{id}/hide")
    public ReviewDto.Response hideReview(@PathVariable long id) {
        return reviews.hide(id);
    }
}
