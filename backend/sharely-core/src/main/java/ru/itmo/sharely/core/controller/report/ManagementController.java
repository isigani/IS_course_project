package ru.itmo.sharely.core.controller.report;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.core.dto.booking.DisputeDto;
import ru.itmo.sharely.core.dto.user.PassportDto;
import ru.itmo.sharely.core.dto.report.ReportDto;
import ru.itmo.sharely.core.entity.booking.DepositDispute;
import ru.itmo.sharely.core.service.booking.DisputeService;
import ru.itmo.sharely.core.service.report.ReportService;
import ru.itmo.sharely.core.service.user.PassportService;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "07. Управление и отчёты", description = "Споры по залогу, отчёты менеджера и журнал доступа к паспортам")
@RestController
@RequestMapping("/api/management")
@RequiredArgsConstructor
public class ManagementController {

    private final DisputeService disputes;
    private final ReportService reports;
    private final PassportService passports;

    @GetMapping("/disputes")
    public Page<DisputeDto.Response> disputes(@RequestParam(defaultValue = "OPEN") DepositDispute.Status status,
                                              Pageable pageable) {
        return disputes.list(status, pageable);
    }

    @PostMapping("/disputes/{id}/resolve")
    public DisputeDto.Response resolve(@PathVariable long id, @Valid @RequestBody DisputeDto.ResolveRequest request) {
        return disputes.resolve(id, request);
    }

    @GetMapping("/reports/utilization")
    public ReportDto.Period<ReportDto.Utilization> utilization(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return reports.utilization(from, to);
    }

    @GetMapping("/reports/revenue")
    public ReportDto.Period<ReportDto.Revenue> revenue(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return reports.revenue(from, to);
    }

    @GetMapping("/reports/damages")
    public ReportDto.Period<ReportDto.Damages> damages(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return reports.damages(from, to);
    }

    @GetMapping("/reports/overdue")
    public List<ReportDto.Overdue> overdue() {
        return reports.overdue();
    }

    @GetMapping("/passport-access")
    public Page<PassportDto.Access> passportAccess(@RequestParam(required = false) Long clientId, Pageable pageable) {
        return passports.accessLog(clientId, pageable);
    }
}
