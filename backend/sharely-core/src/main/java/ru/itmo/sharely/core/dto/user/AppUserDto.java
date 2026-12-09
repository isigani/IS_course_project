package ru.itmo.sharely.core.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ru.itmo.sharely.core.entity.user.AppUser;

import java.time.OffsetDateTime;

public final class AppUserDto {

    private AppUserDto() {
    }

    public record Request(
            @NotBlank @Size(max = 150) String fullName,
            @NotBlank @Size(max = 254) @Email String email,
            @NotBlank @Pattern(regexp = "^\\+[0-9]{10,15}$") String phone,
            @NotNull AppUser.Role role,
            Boolean emailVerified,
            Boolean blocked,
            @Size(min = 8, max = 72) String password
    ) {
    }

    public record Response(
            Long id,
            String fullName,
            String email,
            String phone,
            AppUser.Role role,
            Boolean emailVerified,
            Boolean blocked,
            OffsetDateTime createdAt
    ) {

        public static Response from(AppUser appUser) {
            return new Response(
                    appUser.getId(),
                    appUser.getFullName(),
                    appUser.getEmail(),
                    appUser.getPhone(),
                    appUser.getRole(),
                    appUser.getEmailVerified(),
                    appUser.getBlocked(),
                    appUser.getCreatedAt()
            );
        }
    }
}
