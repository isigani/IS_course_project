package ru.itmo.sharely.common.security;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.common.Problems;

import java.util.Arrays;

public final class CurrentUser {

    private CurrentUser() {
    }

    public static long id() {
        return Long.parseLong(token().getToken().getSubject());
    }

    public static String role() {
        return token().getToken().getClaimAsString(JwtConfig.ROLE_CLAIM);
    }

    public static boolean hasAnyRole(String... roles) {
        String role = role();
        return Arrays.asList(roles).contains(role);
    }

    private static JwtAuthenticationToken token() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwt) {
            return jwt;
        }
        throw new ApiException(HttpStatus.UNAUTHORIZED, Problems.UNAUTHORIZED);
    }
}
