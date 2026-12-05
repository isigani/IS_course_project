package ru.itmo.sharely.core.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.core.dto.TransferDto;
import ru.itmo.sharely.core.service.fleet.TransferService;

@RestController
@RequestMapping("/api/transfers")
public class TransferController extends CrudController<Long, TransferDto.Request, TransferDto.Response> {

    public TransferController(TransferService service) {
        super(service);
    }
}
