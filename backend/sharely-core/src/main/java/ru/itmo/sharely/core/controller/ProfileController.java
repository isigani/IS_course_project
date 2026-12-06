package ru.itmo.sharely.core.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.core.dto.PassportDto;
import ru.itmo.sharely.core.service.user.PassportService;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final PassportService passports;

    @GetMapping("/passport")
    public PassportDto.Mine passport() {
        return passports.mine();
    }

    @PutMapping("/passport")
    public PassportDto.Mine submitPassport(@Valid @RequestBody PassportDto.Request request) {
        return passports.submit(request);
    }
}
