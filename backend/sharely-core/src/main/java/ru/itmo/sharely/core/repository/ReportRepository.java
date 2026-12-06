package ru.itmo.sharely.core.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.itmo.sharely.core.dto.ReportDto;

import java.time.LocalDate;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class ReportRepository {

    private final JdbcClient jdbc;

    public List<ReportDto.Utilization> utilization(LocalDate from, LocalDate to) {
        return period("SELECT * FROM sharely_core.report_utilization(?, ?)", from, to, ReportDto.Utilization.class);
    }

    public List<ReportDto.Revenue> revenue(LocalDate from, LocalDate to) {
        return period("SELECT * FROM sharely_core.report_revenue(?, ?)", from, to, ReportDto.Revenue.class);
    }

    public List<ReportDto.Damages> damages(LocalDate from, LocalDate to) {
        return period("SELECT * FROM sharely_core.report_damages(?, ?)", from, to, ReportDto.Damages.class);
    }

    public List<ReportDto.Overdue> overdue() {
        return jdbc.sql("SELECT * FROM sharely_core.report_overdue()").query(ReportDto.Overdue.class).list();
    }

    private <T> List<T> period(String sql, LocalDate from, LocalDate to, Class<T> type) {
        return jdbc.sql(sql).params(from, to).query(type).list();
    }
}
