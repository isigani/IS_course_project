package ru.itmo.sharely.rating.security;

import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;
import ru.itmo.sharely.common.security.Roles;
import ru.itmo.sharely.common.security.SecurityRules;

@Component
public class RatingSecurityRules implements SecurityRules {

    @Override
    public void configure(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry auth) {
        auth
                .requestMatchers(HttpMethod.GET, "/api/rating/me", "/api/rating/me/history").hasRole(Roles.CLIENT)
                .requestMatchers(HttpMethod.POST, "/api/rating/reviews").hasRole(Roles.CLIENT)
                .requestMatchers(HttpMethod.GET, "/api/rating/clients/**").hasAnyRole(Roles.STAFF)
                .requestMatchers(HttpMethod.POST, "/api/rating/clients/*/adjust", "/api/rating/reviews/*/hide")
                .hasAnyRole(Roles.MANAGEMENT)
                .requestMatchers(HttpMethod.GET, "/api/reviews/**").permitAll()
                .requestMatchers(HttpMethod.PUT, "/api/reviews/**").hasAnyRole(Roles.MANAGEMENT)
                .requestMatchers(HttpMethod.GET, "/api/rating-events/**").hasAnyRole(Roles.STAFF);
    }
}
