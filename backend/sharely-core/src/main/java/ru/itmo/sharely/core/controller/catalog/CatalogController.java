package ru.itmo.sharely.core.controller.catalog;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.core.dto.catalog.CatalogDto;
import ru.itmo.sharely.core.service.catalog.CatalogService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.springframework.format.annotation.DateTimeFormat.ISO.DATE;

@Tag(name = "02. Каталог", description = "Поиск моделей, фильтры, доступные единицы с учётом технологического дня")
@RestController
@RequestMapping("/api/catalog")
@RequiredArgsConstructor
public class CatalogController {

    private final CatalogService catalogService;

    @GetMapping("/categories")
    public List<CatalogDto.CategoryItem> categories() {
        return catalogService.categories();
    }

    @GetMapping("/points")
    public List<CatalogDto.PointAvailability> points() {
        return catalogService.points();
    }

    @GetMapping("/models")
    public Page<CatalogDto.ModelSummary> search(
            @RequestParam(required = false) @DateTimeFormat(iso = DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DATE) LocalDate end,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long pointId,
            @RequestParam(required = false) BigDecimal maxRate,
            @RequestParam(required = false) String text,
            @RequestParam(required = false) String costClass,
            @RequestParam(defaultValue = "false") boolean onlyAvailable,
            @RequestParam(defaultValue = "PRICE_ASC") CatalogDto.Sort sort,
            @PageableDefault(size = 20) Pageable pageable) {
        return catalogService.search(start, end, categoryId, pointId, maxRate, text, costClass, onlyAvailable,
                sort, pageable);
    }

    @GetMapping("/models/{id}")
    public CatalogDto.ModelCard card(
            @PathVariable long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DATE) LocalDate end) {
        return catalogService.card(id, start, end);
    }

    @GetMapping("/models/{id}/calendar")
    public List<CatalogDto.DayAvailability> calendar(
            @PathVariable long id,
            @RequestParam long pointId,
            @RequestParam(required = false) @DateTimeFormat(iso = DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DATE) LocalDate to) {
        return catalogService.calendar(id, pointId, from, to);
    }

    @GetMapping("/models/{id}/reviews")
    public Page<CatalogDto.Review> reviews(@PathVariable long id, @PageableDefault(size = 10) Pageable pageable) {
        return catalogService.reviews(id, pageable);
    }

    @GetMapping("/models/{id}/free-units")
    public List<CatalogDto.FreeUnit> freeUnits(
            @PathVariable long id,
            @RequestParam long pointId,
            @RequestParam @DateTimeFormat(iso = DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DATE) LocalDate end) {
        return catalogService.freeUnitList(id, pointId, start, end);
    }
}
