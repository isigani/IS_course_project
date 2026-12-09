package ru.itmo.sharely.payment.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.CrudController;
import ru.itmo.sharely.payment.dto.PaymentDto;
import ru.itmo.sharely.payment.service.PaymentService;

@Tag(name = "02. CRUD: Платежи", description = "Справочный CRUD по таблице платежей")
@RestController
@RequestMapping("/api/payments")
public class PaymentController extends CrudController<Long, PaymentDto.Request, PaymentDto.Response> {

    public PaymentController(PaymentService service) {
        super(service);
    }
}
