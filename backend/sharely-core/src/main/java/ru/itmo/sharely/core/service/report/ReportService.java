package ru.itmo.sharely.core.service.report;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.core.dto.report.ReportDto;
import ru.itmo.sharely.core.repository.report.ReportRepository;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.function.BiFunction;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ReportService {

    public static final int DEFAULT_DAYS = 30;
    private static final int MAX_DAYS = 366;

    private final ReportRepository reports;

    public ReportDto.Period<ReportDto.Utilization> utilization(LocalDate from, LocalDate to) {
        return period(from, to, reports::utilization);
    }

    public ReportDto.Period<ReportDto.Revenue> revenue(LocalDate from, LocalDate to) {
        return period(from, to, reports::revenue);
    }

    public ReportDto.Period<ReportDto.Damages> damages(LocalDate from, LocalDate to) {
        return period(from, to, reports::damages);
    }

    public List<ReportDto.Overdue> overdue() {
        return reports.overdue();
    }

    private static <T> ReportDto.Period<T> period(LocalDate from, LocalDate to,
                                                  BiFunction<LocalDate, LocalDate, List<T>> query) {
        LocalDate end = to != null ? to : LocalDate.now();
        LocalDate start = from != null ? from : end.minusDays(DEFAULT_DAYS - 1);
        if (start.isAfter(end)) {
            throw ApiException.badRequest("Начало периода позже окончания");
        }
        if (ChronoUnit.DAYS.between(start, end) >= MAX_DAYS) {
            throw ApiException.badRequest("Период отчета не больше " + MAX_DAYS + " суток");
        }
        return new ReportDto.Period<>(start, end, query.apply(start, end));
    }
}
