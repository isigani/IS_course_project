package ru.itmo.sharely.core.controller.auth;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.sharely.common.security.CurrentUser;
import ru.itmo.sharely.core.dto.user.AppUserDto;
import ru.itmo.sharely.core.dto.auth.AuthDto;
import ru.itmo.sharely.core.service.auth.AuthService;
import ru.itmo.sharely.core.service.auth.EmailVerificationService;
import ru.itmo.sharely.core.service.auth.PasswordResetService;

@Tag(name = "01. Аутентификация", description = "Регистрация, вход, подтверждение e-mail и восстановление пароля")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final EmailVerificationService emailVerification;
    private final PasswordResetService passwordReset;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthDto.TokenResponse register(@Valid @RequestBody AuthDto.RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthDto.TokenResponse login(@Valid @RequestBody AuthDto.LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public AppUserDto.Response me() {
        return authService.me();
    }

    @PostMapping("/email/confirm")
    public AppUserDto.Response confirmEmail(@Valid @RequestBody AuthDto.ConfirmEmailRequest request) {
        emailVerification.confirm(CurrentUser.id(), request.code());
        return authService.me();
    }

    @PostMapping("/email/resend")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void resendEmailCode() {
        emailVerification.resend(CurrentUser.id());
    }

    @PostMapping("/password/forgot")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void forgotPassword(@Valid @RequestBody AuthDto.ForgotPasswordRequest request) {
        passwordReset.requestReset(request.email());
    }

    @PostMapping("/password/reset")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetPassword(@Valid @RequestBody AuthDto.ResetPasswordRequest request) {
        passwordReset.reset(request.userId(), request.token(), request.newPassword());
    }
}
