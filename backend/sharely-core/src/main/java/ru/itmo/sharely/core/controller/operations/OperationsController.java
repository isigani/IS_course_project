package ru.itmo.sharely.core.controller.operations;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.core.dto.operations.OperationsDto;
import ru.itmo.sharely.core.dto.user.PassportDto;
import ru.itmo.sharely.core.dto.operations.RepairDto;
import ru.itmo.sharely.core.dto.fleet.TransferDto;
import ru.itmo.sharely.core.service.operations.HandoverService;
import ru.itmo.sharely.core.service.operations.InspectionFlowService;
import ru.itmo.sharely.core.service.operations.RepairService;
import ru.itmo.sharely.core.service.operations.TransferFlowService;
import ru.itmo.sharely.core.service.user.PassportService;

import java.util.List;

@Tag(name = "04. Операции пункта и ремонт", description = "Выдача, приём, акты, техосмотр и ремонт оборудования")
@RestController
@RequestMapping("/api/operations")
@RequiredArgsConstructor
public class OperationsController {

    private final HandoverService handover;
    private final InspectionFlowService inspections;
    private final TransferFlowService transfers;
    private final PassportService passports;
    private final RepairService repairs;

    @GetMapping("/rentals/by-code/{code}")
    public List<OperationsDto.RentalCard> findByCode(@PathVariable String code) {
        return handover.findByCode(code);
    }

    @PostMapping("/rentals/{id}/issue")
    public OperationsDto.Handover issue(@PathVariable long id, @Valid @RequestBody OperationsDto.IssueRequest request) {
        return handover.issue(id, request);
    }

    @PostMapping("/rentals/{id}/return")
    public OperationsDto.Handover accept(@PathVariable long id,
                                         @Valid @RequestBody OperationsDto.ReturnRequest request) {
        return handover.accept(id, request);
    }

    @GetMapping("/rentals/{id}/passport")
    public PassportDto.ForStaff passport(@PathVariable long id) {
        return passports.masked(id);
    }

    @PostMapping("/rentals/{id}/passport/reveal")
    public PassportDto.ForStaff revealPassport(@PathVariable long id) {
        return passports.reveal(id);
    }

    @GetMapping("/inspections/queue")
    public List<OperationsDto.RentalCard> queue() {
        return inspections.queue();
    }

    @PostMapping("/rentals/{id}/inspection")
    @ResponseStatus(HttpStatus.CREATED)
    public OperationsDto.InspectionView startInspection(@PathVariable long id) {
        return inspections.start(id);
    }

    @PostMapping("/inspections/{id}/damages")
    @ResponseStatus(HttpStatus.CREATED)
    public OperationsDto.InspectionView addDamage(@PathVariable long id,
                                                  @Valid @RequestBody OperationsDto.DamageRequest request) {
        return inspections.addDamage(id, request);
    }

    @PostMapping("/inspections/{id}/finish")
    public OperationsDto.Settlement finish(@PathVariable long id,
                                           @Valid @RequestBody OperationsDto.FinishRequest request) {
        return inspections.finish(id, request);
    }

    @GetMapping("/transfers")
    public List<TransferDto.Response> transfers() {
        return transfers.mine();
    }

    @PostMapping("/transfers")
    @ResponseStatus(HttpStatus.CREATED)
    public TransferDto.Response createTransfer(@Valid @RequestBody TransferDto.ManualRequest request) {
        return transfers.create(request);
    }

    @PostMapping("/transfers/{id}/send")
    public TransferDto.Response sendTransfer(@PathVariable long id) {
        return transfers.send(id);
    }

    @PostMapping("/transfers/{id}/receive")
    public TransferDto.Response receiveTransfer(@PathVariable long id) {
        return transfers.receive(id);
    }

    @PostMapping("/transfers/{id}/cancel")
    public TransferDto.Response cancelTransfer(@PathVariable long id) {
        return transfers.cancel(id);
    }

    @GetMapping("/repairs")
    public List<RepairDto.Response> repairs() {
        return repairs.open();
    }

    @PostMapping("/repairs")
    @ResponseStatus(HttpStatus.CREATED)
    public RepairDto.Response sendToRepair(@Valid @RequestBody RepairDto.SendRequest request) {
        return repairs.send(request);
    }

    @PostMapping("/repairs/{id}/complete")
    public RepairDto.Response completeRepair(@PathVariable long id,
                                             @Valid @RequestBody RepairDto.CompleteRequest request) {
        return repairs.complete(id, request);
    }
}
