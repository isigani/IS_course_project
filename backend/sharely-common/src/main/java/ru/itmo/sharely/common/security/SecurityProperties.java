package ru.itmo.sharely.common.security;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;
import java.util.List;

@ConfigurationProperties(prefix = "sharely.security")
public record SecurityProperties(
        String jwtSecret,
        @DefaultValue("sharely") String jwtIssuer,
        @DefaultValue("1h") Duration jwtTtl,
        @DefaultValue("http://localhost:5173") List<String> corsOrigins
) {
}
