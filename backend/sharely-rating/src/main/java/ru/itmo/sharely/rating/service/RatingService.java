package ru.itmo.sharely.rating.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.common.events.EventHandler;
import ru.itmo.sharely.common.security.CurrentUser;
import ru.itmo.sharely.rating.dto.RatingDto;
import ru.itmo.sharely.rating.dto.RatingEventDto;
import ru.itmo.sharely.rating.entity.RatingEvent;
import ru.itmo.sharely.rating.repository.ClientRatingRepository;
import ru.itmo.sharely.rating.repository.RatingEventRepository;

import java.util.Locale;
import java.util.Optional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class RatingService {

    private static final int MIN_RATING = 0;
    private static final int MAX_RATING = 100;
    private static final String SETTING_PREFIX = "rating.";
    private static final String OVERDUE_MAX = "rating.overdue_max";

    private final ClientRatingRepository clients;
    private final RatingEventRepository events;
    private final RatingSync sync;

    public Optional<RatingEvent> applyRule(long rentalId, RatingEvent.Type type, int days) {
        if (type == RatingEvent.Type.MANUAL) {
            throw EventHandler.rejected("Ручная корректировка рейтинга выполняется менеджером");
        }
        long clientId = clients.clientOfRental(rentalId)
                .orElseThrow(() -> EventHandler.rejected("Аренда не найдена: " + rentalId));
        int current = lockRating(clientId);
        if (events.existsByRentalIdAndEventType(rentalId, type)) {
            log.atInfo()
                    .addKeyValue("clientId", clientId)
                    .addKeyValue("rentalId", rentalId)
                    .addKeyValue("eventType", type)
                    .log("Правило рейтинга уже применено к аренде");
            return Optional.empty();
        }
        return Optional.of(record(clientId, current, rentalId, type, ruleDelta(type, days), null));
    }

    public RatingEventDto.Response adjust(long clientId, int delta, String comment) {
        RatingEvent event = record(clientId, lockRating(clientId), null, RatingEvent.Type.MANUAL, delta, comment);
        log.atInfo()
                .addKeyValue("clientId", clientId)
                .addKeyValue("managerId", CurrentUser.id())
                .addKeyValue("delta", delta)
                .log("Рейтинг скорректирован вручную");
        return RatingEventDto.Response.from(event);
    }

    @Transactional(readOnly = true)
    public RatingDto.Summary summary(long clientId) {
        return clients.summary(clientId).orElseThrow(() -> ApiException.notFound("ClientProfile", clientId));
    }

    @Transactional(readOnly = true)
    public RatingDto.Summary mySummary() {
        return summary(currentClient());
    }

    @Transactional(readOnly = true)
    public Page<RatingEventDto.Response> history(long clientId, Pageable pageable) {
        return events.findByClientIdOrderByIdDesc(clientId, pageable).map(RatingEventDto.Response::from);
    }

    @Transactional(readOnly = true)
    public Page<RatingEventDto.Response> myHistory(Pageable pageable) {
        return history(currentClient(), pageable);
    }

    public long currentClient() {
        return clients.clientOfUser(CurrentUser.id())
                .orElseThrow(() -> ApiException.notFound("ClientProfile", "user " + CurrentUser.id()));
    }

    private RatingEvent record(long clientId, int current, Long rentalId, RatingEvent.Type type, int delta,
                               String comment) {
        int after = Math.max(MIN_RATING, Math.min(MAX_RATING, current + delta));
        RatingEvent event = new RatingEvent();
        event.setClientId(clientId);
        event.setRentalId(rentalId);
        event.setEventType(type);
        event.setDelta(delta);
        event.setRatingAfter(after);
        event.setComment(comment);
        events.save(event);
        clients.updateRating(clientId, after);
        sync.rating(clientId, after);
        log.atInfo()
                .addKeyValue("clientId", clientId)
                .addKeyValue("rentalId", rentalId)
                .addKeyValue("eventType", type)
                .addKeyValue("delta", delta)
                .addKeyValue("ratingBefore", current)
                .addKeyValue("ratingAfter", after)
                .log("Рейтинг клиента пересчитан");
        return event;
    }

    private int lockRating(long clientId) {
        return clients.lockRating(clientId).orElseThrow(() -> ApiException.notFound("ClientProfile", clientId));
    }

    private int ruleDelta(RatingEvent.Type type, int days) {
        int delta = setting(SETTING_PREFIX + type.name().toLowerCase(Locale.ROOT));
        if (type == RatingEvent.Type.OVERDUE) {
            return Math.max(delta * Math.max(days, 1), setting(OVERDUE_MAX));
        }
        return delta;
    }

    private int setting(String key) {
        return clients.settingNumber(key)
                .orElseThrow(() -> EventHandler.rejected("Не задана настройка " + key))
                .intValue();
    }
}
