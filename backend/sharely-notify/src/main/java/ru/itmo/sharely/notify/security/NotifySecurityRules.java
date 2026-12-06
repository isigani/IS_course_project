package ru.itmo.sharely.notify.security;

import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;
import ru.itmo.sharely.common.security.Roles;
import ru.itmo.sharely.common.security.SecurityRules;

@Component
public class NotifySecurityRules implements SecurityRules {

    @Override
    public void configure(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry auth) {
        auth
                .requestMatchers("/api/cabinet/**").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/notifications/**").hasAnyRole(Roles.MANAGEMENT);
    }
}
