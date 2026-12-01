package ru.itmo.sharely.rating.service;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.rating.dto.RatingEventDto;
import ru.itmo.sharely.rating.entity.RatingEvent;

@Service
public class RatingEventService extends CrudService<RatingEvent, Long, RatingEventDto.Request, RatingEventDto.Response> {

    public RatingEventService(EntityRepository repository) {
        super(repository, RatingEvent.class, RatingEvent::new, RatingEventDto.Response::from);
    }

    @Override
    protected void apply(RatingEvent ratingEvent, RatingEventDto.Request request) {
        ratingEvent.setClientId(request.clientId());
        ratingEvent.setRentalId(request.rentalId());
        ratingEvent.setEventType(request.eventType());
        ratingEvent.setDelta(request.delta());
        ratingEvent.setRatingAfter(request.ratingAfter());
        ratingEvent.setComment(request.comment());
    }
}
