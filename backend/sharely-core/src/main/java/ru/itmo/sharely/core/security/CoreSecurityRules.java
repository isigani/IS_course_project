package ru.itmo.sharely.core.security;

import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;
import ru.itmo.sharely.common.security.Roles;
import ru.itmo.sharely.common.security.SecurityRules;

@Component
public class CoreSecurityRules implements SecurityRules {

    @Override
    public void configure(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry auth) {
        auth
                .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login",
                        "/api/auth/password/forgot", "/api/auth/password/reset").permitAll()
                .requestMatchers("/api/auth/**").authenticated()
                .requestMatchers("/api/bookings/**", "/api/profile/**").hasRole(Roles.CLIENT)
                .requestMatchers("/api/operations/inspections/**", "/api/operations/rentals/*/inspection")
                .hasRole(Roles.TECHNICIAN)
                .requestMatchers("/api/operations/repairs/**").hasRole(Roles.TECHNICIAN)
                .requestMatchers(HttpMethod.POST, "/api/operations/transfers").hasAnyRole(Roles.MANAGEMENT)
                .requestMatchers("/api/operations/transfers/*/cancel").hasAnyRole(Roles.MANAGEMENT)
                .requestMatchers("/api/operations/**").hasRole(Roles.EMPLOYEE)
                .requestMatchers(HttpMethod.GET, "/api/catalog/models/*/free-units").hasAnyRole(Roles.STAFF)
                .requestMatchers(HttpMethod.GET, "/api/catalog/**").permitAll()
                .requestMatchers(HttpMethod.GET,
                        "/api/categories/**", "/api/models/**", "/api/model-photos/**",
                        "/api/points/**", "/api/trust-levels/**").permitAll()
                .requestMatchers("/api/management/passport-access/**").hasRole(Roles.ADMIN)
                .requestMatchers("/api/management/**").hasAnyRole(Roles.MANAGEMENT)
                .requestMatchers("/api/users/**", "/api/settings/**", "/api/outbox-events/**").hasRole(Roles.ADMIN)
                .requestMatchers("/api/trust-levels/**").hasRole(Roles.ADMIN)
                .requestMatchers(HttpMethod.GET, "/api/damage-prices/**").hasAnyRole(Roles.STAFF)
                .requestMatchers("/api/damage-prices/**").hasRole(Roles.ADMIN)
                .requestMatchers(HttpMethod.GET,
                        "/api/units/**", "/api/checklist-items/**", "/api/stock-norms/**",
                        "/api/employee-points/**", "/api/buyouts/**").hasAnyRole(Roles.STAFF)
                .requestMatchers(
                        "/api/categories/**", "/api/models/**", "/api/model-photos/**", "/api/points/**",
                        "/api/units/**", "/api/checklist-items/**", "/api/stock-norms/**",
                        "/api/employee-points/**", "/api/buyouts/**").hasAnyRole(Roles.MANAGEMENT)
                .requestMatchers(HttpMethod.GET,
                        "/api/rentals/**", "/api/clients/**", "/api/acts/**", "/api/act-photos/**",
                        "/api/transfers/**", "/api/inspections/**", "/api/damage-items/**").hasAnyRole(Roles.STAFF)
                .requestMatchers(
                        "/api/rentals/**", "/api/clients/**", "/api/acts/**", "/api/act-photos/**",
                        "/api/inspections/**", "/api/damage-items/**").hasRole(Roles.ADMIN);
    }
}
