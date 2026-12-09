package ru.itmo.sharely.core.service.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.security.JwtConfig;
import ru.itmo.sharely.common.security.Roles;
import ru.itmo.sharely.common.security.SecurityProperties;
import ru.itmo.sharely.core.dto.user.AppUserDto;
import ru.itmo.sharely.core.dto.auth.AuthDto;
import ru.itmo.sharely.core.entity.user.AppUser;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TokenService {

    private final JwtEncoder jwtEncoder;
    private final SecurityProperties properties;

    public static final String SERVICE_SUBJECT = "sharely-core";

    public AuthDto.TokenResponse issue(AppUser user) {
        String token = encode(String.valueOf(user.getId()), user.getRole().name(), user.getFullName(),
                properties.jwtTtl());
        return new AuthDto.TokenResponse(token, "Bearer", properties.jwtTtl().toSeconds(),
                AppUserDto.Response.from(user));
    }

    public String issueServiceToken(Duration ttl) {
        return encode(SERVICE_SUBJECT, Roles.SERVICE, SERVICE_SUBJECT, ttl);
    }

    private String encode(String subject, String role, String name, Duration ttl) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .id(UUID.randomUUID().toString())
                .issuer(properties.jwtIssuer())
                .issuedAt(now)
                .expiresAt(now.plus(ttl))
                .subject(subject)
                .claim(JwtConfig.ROLE_CLAIM, role)
                .claim(JwtConfig.NAME_CLAIM, name)
                .build();
        JwsHeader header = JwsHeader.with(JwtConfig.ALGORITHM).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
