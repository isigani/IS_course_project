package ru.itmo.sharely.core.controller.user;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.core.dto.user.DebtDto;
import ru.itmo.sharely.core.dto.user.PassportDto;
import ru.itmo.sharely.core.service.user.DebtService;
import ru.itmo.sharely.core.service.user.PassportService;

@Tag(name = "06. Профиль и паспорт", description = "Профиль клиента, ввод и маскированный просмотр паспортных данных")
@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final PassportService passports;
    private final DebtService debts;

    @GetMapping("/debt")
    public DebtDto.Debt debt() {
        return debts.mine();
    }

    @PostMapping("/debt/pay")
    public DebtDto.Debt payDebt() {
        return debts.pay();
    }

    @GetMapping("/passport")
    public PassportDto.Mine passport() {
        return passports.mine();
    }

    @PutMapping("/passport")
    public PassportDto.Mine submitPassport(@Valid @RequestBody PassportDto.Request request) {
        return passports.submit(request);
    }
}
