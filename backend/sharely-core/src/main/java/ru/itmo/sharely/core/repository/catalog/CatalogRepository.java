package ru.itmo.sharely.core.repository.catalog;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import ru.itmo.sharely.core.dto.catalog.CatalogDto;
import ru.itmo.sharely.core.entity.fleet.EquipmentUnit;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class CatalogRepository {

    private static final String SEARCH = """
            SELECT s.model_id, s.name, s.daily_rate, s.cost_class, s.free_count, s.avg_score,
                   COUNT(*) OVER () AS total
            FROM search_models(CAST(:start AS DATE), CAST(:end AS DATE), CAST(:category AS BIGINT),
                                            CAST(:point AS BIGINT), CAST(:maxRate AS NUMERIC),
                                            CAST(:text AS VARCHAR)) AS s
            WHERE (CAST(:costClass AS CHAR(1)) IS NULL OR s.cost_class = CAST(:costClass AS CHAR(1)))
              AND (NOT :onlyAvailable OR s.free_count > 0)
            """;

    private final EntityManager entityManager;

    public Page<CatalogDto.ModelSummary> searchModels(CatalogDto.SearchFilter filter, Pageable pageable) {
        String order = switch (filter.sort()) {
            case PRICE_ASC -> "s.daily_rate, s.model_id";
            case PRICE_DESC -> "s.daily_rate DESC, s.model_id";
            case RATING -> "s.avg_score DESC NULLS LAST, s.daily_rate, s.model_id";
            case AVAILABILITY -> "s.free_count DESC, s.daily_rate, s.model_id";
        };
        Query query = entityManager.createNativeQuery(SEARCH + " ORDER BY " + order + " LIMIT :limit OFFSET :offset")
                .setParameter("start", filter.start())
                .setParameter("end", filter.end())
                .setParameter("category", filter.categoryId())
                .setParameter("point", filter.pointId())
                .setParameter("maxRate", filter.maxRate())
                .setParameter("text", escapeLike(filter.text()))
                .setParameter("costClass", filter.costClass())
                .setParameter("onlyAvailable", filter.onlyAvailable())
                .setParameter("limit", pageable.getPageSize())
                .setParameter("offset", pageable.getOffset());
        List<Object[]> rows = rows(query);
        Map<Long, String> photos = firstPhotos(rows.stream().map(r -> number(r[0])).toList());
        return page(rows, pageable, 6, r -> new CatalogDto.ModelSummary(
                number(r[0]), (String) r[1], (BigDecimal) r[2], String.valueOf(r[3]).trim(),
                number(r[4]), (BigDecimal) r[5], photos.get(number(r[0]))));
    }

    public Optional<CatalogDto.ModelSummary> modelSummary(long modelId, long categoryId, String name,
                                                          LocalDate start, LocalDate end) {
        CatalogDto.SearchFilter filter = new CatalogDto.SearchFilter(start, end, categoryId, null, null, name,
                null, false, CatalogDto.Sort.PRICE_ASC);
        return searchModels(filter, Pageable.ofSize(1000)).stream()
                .filter(m -> m.id() == modelId)
                .findFirst();
    }

    @SuppressWarnings("unchecked")
    public List<EquipmentUnit> freeUnits(long modelId, long pointId, LocalDate start, LocalDate end) {
        return entityManager.createNativeQuery(
                        "SELECT * FROM free_units(:model, :point, :start, :end)", EquipmentUnit.class)
                .setParameter("model", modelId)
                .setParameter("point", pointId)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();
    }

    public List<CatalogDto.PointAvailability> pointAvailability(long modelId, LocalDate start, LocalDate end) {
        Query query = entityManager.createNativeQuery("""
                        SELECT p.id, p.name, p.address, p.work_hours,
                               (SELECT COUNT(*) FROM free_units(:model, p.id, :start, :end))
                        FROM pickup_point AS p
                        WHERE p.active
                        ORDER BY p.id
                        """)
                .setParameter("model", modelId)
                .setParameter("start", start)
                .setParameter("end", end);
        return rows(query).stream()
                .map(r -> new CatalogDto.PointAvailability(
                        number(r[0]), (String) r[1], (String) r[2], (String) r[3], number(r[4])))
                .toList();
    }

    public List<CatalogDto.DayAvailability> dayAvailability(long modelId, long pointId, LocalDate from, LocalDate to) {
        Query query = entityManager.createNativeQuery("""
                        SELECT CAST(d AS DATE),
                               (SELECT COUNT(*) FROM free_units(:model, :point,
                                                                             CAST(d AS DATE), CAST(d AS DATE)))
                        FROM generate_series(CAST(:from AS DATE), CAST(:to AS DATE), INTERVAL '1 day') AS d
                        ORDER BY 1
                        """)
                .setParameter("model", modelId)
                .setParameter("point", pointId)
                .setParameter("from", from)
                .setParameter("to", to);
        return rows(query).stream()
                .map(r -> new CatalogDto.DayAvailability(date(r[0]), number(r[1])))
                .toList();
    }

    public List<CatalogDto.CategoryItem> categories() {
        Query query = entityManager.createNativeQuery("""
                SELECT c.id, c.name, c.description,
                       (SELECT COUNT(*) FROM equipment_model AS m
                        WHERE m.category_id = c.id AND m.published)
                FROM category AS c
                ORDER BY c.name
                """);
        return rows(query).stream()
                .map(r -> new CatalogDto.CategoryItem(number(r[0]), (String) r[1], (String) r[2], number(r[3])))
                .toList();
    }

    public Page<CatalogDto.Review> reviews(long modelId, Pageable pageable) {
        Query query = entityManager.createNativeQuery("""
                        SELECT rv.id, rv.score, rv.text, rv.created_at, COUNT(*) OVER ()
                        FROM review AS rv
                        JOIN rental AS r ON r.id = rv.rental_id
                        JOIN equipment_unit AS u ON u.id = r.unit_id
                        WHERE u.model_id = :model AND NOT rv.hidden
                        ORDER BY rv.created_at DESC, rv.id DESC
                        LIMIT :limit OFFSET :offset
                        """)
                .setParameter("model", modelId)
                .setParameter("limit", pageable.getPageSize())
                .setParameter("offset", pageable.getOffset());
        return page(rows(query), pageable, 4,
                r -> new CatalogDto.Review(number(r[0]), (int) number(r[1]), (String) r[2], timestamp(r[3])));
    }

    public long reviewCount(long modelId) {
        return reviews(modelId, Pageable.ofSize(1)).getTotalElements();
    }

    private Map<Long, String> firstPhotos(List<Long> modelIds) {
        if (modelIds.isEmpty()) {
            return Map.of();
        }
        Query query = entityManager.createNativeQuery("""
                        SELECT DISTINCT ON (model_id) model_id, url
                        FROM model_photo
                        WHERE model_id IN (:ids)
                        ORDER BY model_id, sort_order
                        """)
                .setParameter("ids", modelIds);
        return rows(query).stream()
                .collect(Collectors.toMap(r -> number(r[0]), r -> (String) r[1]));
    }

    private static <T> Page<T> page(List<Object[]> rows, Pageable pageable, int totalColumn,
                                    Function<Object[], T> mapper) {
        long total = rows.isEmpty() ? pageable.getOffset() : number(rows.get(0)[totalColumn]);
        return new PageImpl<>(rows.stream().map(mapper).toList(), pageable, total);
    }

    @SuppressWarnings("unchecked")
    private static List<Object[]> rows(Query query) {
        return query.getResultList();
    }

    private static long number(Object value) {
        return ((Number) value).longValue();
    }

    private static LocalDate date(Object value) {
        return value instanceof Date d ? d.toLocalDate() : (LocalDate) value;
    }

    private static OffsetDateTime timestamp(Object value) {
        if (value instanceof Timestamp t) {
            return t.toInstant().atOffset(ZoneOffset.UTC);
        }
        if (value instanceof Instant i) {
            return i.atOffset(ZoneOffset.UTC);
        }
        return (OffsetDateTime) value;
    }

    private static String escapeLike(String text) {
        if (text == null) {
            return null;
        }
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
