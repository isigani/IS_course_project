package ru.itmo.sharely.common.test;

import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import ru.itmo.sharely.common.security.JwtConfig;
import ru.itmo.sharely.common.security.SecurityProperties;

import java.time.Duration;
import java.time.Instant;

public final class TestTokens {

    private static final Duration TTL = Duration.ofMinutes(5);

    private TestTokens() {
    }

    public static String issue(JwtEncoder encoder, SecurityProperties security, long userId, String role) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(security.jwtIssuer())
                .subject(String.valueOf(userId))
                .issuedAt(now)
                .expiresAt(now.plus(TTL))
                .claim(JwtConfig.ROLE_CLAIM, role)
                .build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(JwtConfig.ALGORITHM).build(), claims))
                .getTokenValue();
    }
}
