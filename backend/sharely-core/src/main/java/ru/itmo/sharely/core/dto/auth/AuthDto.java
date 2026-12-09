package ru.itmo.sharely.core.dto.auth;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ru.itmo.sharely.core.dto.user.AppUserDto;

import java.time.LocalDate;

public final class AuthDto {

    private AuthDto() {
    }

    public record RegisterRequest(
            @NotBlank @Size(max = 150) String fullName,
            @NotBlank @Size(max = 254) @Email String email,
            @NotBlank @Pattern(regexp = "^\\+[0-9]{10,15}$") String phone,
            @NotBlank @Size(min = 8, max = 72) String password,
            @NotNull @Past LocalDate birthDate,
            @AssertTrue(message = "нужно согласие на обработку персональных данных") boolean pdConsent
    ) {

        @Override
        public String toString() {
            return "RegisterRequest[email=" + email + "]";
        }
    }

    public record LoginRequest(
            @NotBlank @Size(max = 254) String email,
            @NotBlank @Size(max = 72) String password
    ) {

        @Override
        public String toString() {
            return "LoginRequest[email=" + email + "]";
        }
    }

    public record ConfirmEmailRequest(
            @NotBlank @Pattern(regexp = "^[0-9]{6}$") String code
    ) {
    }

    public record ForgotPasswordRequest(
            @NotBlank @Size(max = 254) String email
    ) {
    }

    public record ResetPasswordRequest(
            @NotNull Long userId,
            @NotBlank @Size(max = 100) String token,
            @NotBlank @Size(min = 8, max = 72) String newPassword
    ) {

        @Override
        public String toString() {
            return "ResetPasswordRequest[userId=" + userId + "]";
        }
    }

    public record TokenResponse(
            String accessToken,
            String tokenType,
            long expiresIn,
            AppUserDto.Response user
    ) {
    }
}
