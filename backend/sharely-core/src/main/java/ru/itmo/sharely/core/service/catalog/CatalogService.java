package ru.itmo.sharely.core.service.catalog;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.core.dto.catalog.CatalogDto;
import ru.itmo.sharely.core.entity.catalog.ChecklistItem;
import ru.itmo.sharely.core.entity.catalog.EquipmentModel;
import ru.itmo.sharely.core.entity.fleet.EquipmentUnit;
import ru.itmo.sharely.core.entity.catalog.ModelPhoto;
import ru.itmo.sharely.core.entity.catalog.PickupPoint;
import ru.itmo.sharely.core.repository.catalog.CatalogRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CatalogService {

    public static final int MAX_PERIOD_DAYS = 90;
    public static final int MAX_CALENDAR_DAYS = 62;
    public static final int MAX_DAYS_AHEAD = 365;

    private final CatalogRepository catalog;
    private final EntityManager entityManager;
    private final Clock clock = Clock.systemDefaultZone();

    public List<CatalogDto.CategoryItem> categories() {
        return catalog.categories();
    }

    public List<CatalogDto.PointAvailability> points() {
        Map<Long, Long> counts = entityManager.createQuery(
                        "SELECT u.point.id, COUNT(u) FROM EquipmentUnit u "
                                + "WHERE u.status = :ready AND u.model.published = TRUE GROUP BY u.point.id",
                        Object[].class)
                .setParameter("ready", EquipmentUnit.Status.READY)
                .getResultStream()
                .collect(Collectors.toMap(r -> (Long) r[0], r -> (Long) r[1]));
        return entityManager.createQuery(
                        "SELECT p FROM PickupPoint p WHERE p.active = TRUE ORDER BY p.id", PickupPoint.class)
                .getResultStream()
                .map(p -> new CatalogDto.PointAvailability(p.getId(), p.getName(), p.getAddress(),
                        p.getWorkHours(), counts.getOrDefault(p.getId(), 0L).intValue()))
                .toList();
    }

    public Page<CatalogDto.ModelSummary> search(LocalDate start, LocalDate end, Long categoryId, Long pointId,
                                                BigDecimal maxRate, String text, String costClass,
                                                boolean onlyAvailable, CatalogDto.Sort sort, Pageable pageable) {
        Period period = period(start, end, 0, MAX_PERIOD_DAYS);
        if (maxRate != null && maxRate.signum() <= 0) {
            throw ApiException.badRequest("Максимальная цена должна быть больше нуля");
        }
        String cls = null;
        if (costClass != null && !costClass.isBlank()) {
            cls = costClass.trim().toUpperCase(Locale.ROOT);
            if (!List.of("A", "B", "C").contains(cls)) {
                throw ApiException.badRequest("Класс стоимости: A, B или C");
            }
        }
        String prefix = text == null || text.isBlank() ? null : text.trim();
        if (prefix != null && prefix.length() > 150) {
            throw ApiException.badRequest("Слишком длинный запрос");
        }
        CatalogDto.SearchFilter filter = new CatalogDto.SearchFilter(period.from(), period.to(), categoryId, pointId, maxRate,
                prefix, cls, onlyAvailable, sort != null ? sort : CatalogDto.Sort.PRICE_ASC);
        return catalog.searchModels(filter, pageable);
    }

    public CatalogDto.ModelCard card(long modelId, LocalDate start, LocalDate end) {
        EquipmentModel model = publishedModel(modelId);
        Period period = period(start, end, 0, MAX_PERIOD_DAYS);
        LocalDate from = period.from();
        LocalDate to = period.to();

        CatalogDto.ModelSummary summary = catalog
                .modelSummary(model.getId(), model.getCategory().getId(), model.getName(), from, to)
                .orElseThrow(() -> ApiException.notFound("EquipmentModel", modelId));
        List<String> photos = entityManager.createQuery(
                        "SELECT p FROM ModelPhoto p WHERE p.model.id = :id ORDER BY p.sortOrder", ModelPhoto.class)
                .setParameter("id", modelId)
                .getResultStream().map(ModelPhoto::getUrl).toList();
        List<String> checklist = entityManager.createQuery(
                        "SELECT c FROM ChecklistItem c WHERE c.model.id = :id ORDER BY c.sortOrder", ChecklistItem.class)
                .setParameter("id", modelId)
                .getResultStream().map(ChecklistItem::getText).toList();

        return new CatalogDto.ModelCard(
                model.getId(),
                model.getName(),
                new CatalogDto.CategoryRef(model.getCategory().getId(), model.getCategory().getName()),
                model.getDescription(),
                model.getSpecs(),
                model.getInstructionUrl(),
                model.getDailyRate(),
                model.getBaseDeposit(),
                model.getCostClass().name(),
                model.getBuyoutAllowed(),
                summary.avgScore(),
                catalog.reviewCount(modelId),
                from,
                to,
                summary.freeCount(),
                photos,
                checklist,
                catalog.pointAvailability(modelId, from, to));
    }

    public List<CatalogDto.DayAvailability> calendar(long modelId, long pointId, LocalDate from, LocalDate to) {
        publishedModel(modelId);
        activePoint(pointId);
        Period period = period(from, to, 30, MAX_CALENDAR_DAYS);
        return catalog.dayAvailability(modelId, pointId, period.from(), period.to());
    }

    public Page<CatalogDto.Review> reviews(long modelId, Pageable pageable) {
        publishedModel(modelId);
        return catalog.reviews(modelId, pageable);
    }

    public List<EquipmentUnit> freeUnits(long modelId, long pointId, LocalDate start, LocalDate end) {
        checkPeriod(start, end, MAX_PERIOD_DAYS);
        return catalog.freeUnits(modelId, pointId, start, end);
    }

    public List<CatalogDto.FreeUnit> freeUnitList(long modelId, long pointId, LocalDate start, LocalDate end) {
        if (entityManager.find(EquipmentModel.class, modelId) == null) {
            throw ApiException.notFound("EquipmentModel", modelId);
        }
        activePoint(pointId);
        return freeUnits(modelId, pointId, start, end).stream()
                .map(u -> new CatalogDto.FreeUnit(u.getId(), u.getInventoryNumber(), pointId, u.getStatus().name()))
                .toList();
    }

    public EquipmentModel publishedModel(long modelId) {
        EquipmentModel model = entityManager.find(EquipmentModel.class, modelId);
        if (model == null || !model.getPublished()) {
            throw ApiException.notFound("EquipmentModel", modelId);
        }
        return model;
    }

    public PickupPoint activePoint(long pointId) {
        PickupPoint point = entityManager.find(PickupPoint.class, pointId);
        if (point == null || !point.getActive()) {
            throw ApiException.notFound("PickupPoint", pointId);
        }
        return point;
    }

    private Period period(LocalDate start, LocalDate end, int defaultLength, int maxDays) {
        LocalDate from = start != null ? start : today();
        LocalDate to = end != null ? end : from.plusDays(defaultLength);
        checkPeriod(from, to, maxDays);
        return new Period(from, to);
    }

    private void checkPeriod(LocalDate start, LocalDate end, int maxDays) {
        if (start == null || end == null) {
            throw ApiException.badRequest("Укажите даты начала и окончания");
        }
        if (start.isBefore(today())) {
            throw ApiException.badRequest("Дата начала не может быть в прошлом");
        }
        if (end.isBefore(start)) {
            throw ApiException.badRequest("Дата окончания раньше даты начала");
        }
        if (ChronoUnit.DAYS.between(start, end) + 1 > maxDays) {
            throw ApiException.badRequest("Период не может быть длиннее " + maxDays + " дней");
        }
        if (start.isAfter(today().plusDays(MAX_DAYS_AHEAD))) {
            throw ApiException.badRequest("Бронировать можно не дальше чем на год вперед");
        }
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private record Period(LocalDate from, LocalDate to) {
    }
}
