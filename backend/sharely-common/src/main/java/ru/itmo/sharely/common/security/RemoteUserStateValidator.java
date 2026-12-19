package ru.itmo.sharely.common.security;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "sharely.security.remote-user-state", havingValue = "true")
public class RemoteUserStateValidator implements OAuth2TokenValidator<Jwt> {

    private static final OAuth2TokenValidatorResult REVOKED = OAuth2TokenValidatorResult.failure(
            new OAuth2Error(OAuth2ErrorCodes.INVALID_TOKEN, "Учетная запись заблокирована или изменена", null));

    private final UserStateRepository states;

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {
        String role = jwt.getClaimAsString(JwtConfig.ROLE_CLAIM);
        if (Roles.SERVICE.equals(role)) {
            return OAuth2TokenValidatorResult.success();
        }
        long userId;
        try {
            userId = Long.parseLong(jwt.getSubject());
        } catch (NumberFormatException e) {
            return REVOKED;
        }
        return states.find(userId)
                .filter(state -> state.blocked() || !state.role().equals(role))
                .map(state -> REVOKED)
                .orElse(OAuth2TokenValidatorResult.success());
    }
}
