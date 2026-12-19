package ru.itmo.sharely.core.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import ru.itmo.sharely.common.security.JwtConfig;
import ru.itmo.sharely.common.security.Roles;
import ru.itmo.sharely.core.repository.user.AppUserRepository;

@Component
@RequiredArgsConstructor
public class UserStateTokenValidator implements OAuth2TokenValidator<Jwt> {

    private static final OAuth2TokenValidatorResult REVOKED = OAuth2TokenValidatorResult.failure(
            new OAuth2Error(OAuth2ErrorCodes.INVALID_TOKEN, "Учетная запись заблокирована или изменена", null));

    private final AppUserRepository users;

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {

        if (Roles.SERVICE.equals(jwt.getClaimAsString(JwtConfig.ROLE_CLAIM))) {
            return OAuth2TokenValidatorResult.success();
        }
        long id;
        try {
            id = Long.parseLong(jwt.getSubject());
        } catch (NumberFormatException e) {
            return REVOKED;
        }
        String role = jwt.getClaimAsString(JwtConfig.ROLE_CLAIM);
        return users.findById(id)
                .filter(user -> !user.getBlocked())
                .filter(user -> user.getRole().name().equals(role))
                .map(user -> OAuth2TokenValidatorResult.success())
                .orElse(REVOKED);
    }
}
