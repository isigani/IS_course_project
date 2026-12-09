package ru.itmo.sharely.core.controller.fleet;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.core.dto.fleet.TransferDto;
import ru.itmo.sharely.core.service.operations.TransferFlowService;

@Tag(name = "05. Перемещения", description = "Автоматические и ручные перемещения оборудования между пунктами")
@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransferFlowService transfers;

    @GetMapping
    public Page<TransferDto.Response> findAll(Pageable pageable) {
        return transfers.page(pageable);
    }

    @GetMapping("/{id}")
    public TransferDto.Response findById(@PathVariable long id) {
        return transfers.get(id);
    }
}
