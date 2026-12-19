package ru.itmo.sharely.payment.security;

import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;
import ru.itmo.sharely.common.security.Roles;
import ru.itmo.sharely.common.security.SecurityRules;

@Component
public class PaymentSecurityRules implements SecurityRules {

    @Override
    public void configure(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry auth) {
        auth
                .requestMatchers(HttpMethod.POST, "/api/payments/stripe/webhook").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/payments/gateway").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/payments/my").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/payments/*/checkout", "/api/payments/*/checkout-session", "/api/payments/*/sync",
                        "/api/payments/*/test-confirm").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/payments/*/refund").hasAnyRole(Roles.MANAGEMENT)
                .requestMatchers(HttpMethod.GET, "/api/payments/**").hasAnyRole(Roles.STAFF);
    }
}
