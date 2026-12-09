package ru.itmo.sharely.common.openapi;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String BEARER_AUTH = "bearerAuth";

    @Bean
    public OpenAPI sharelyOpenApi(@Value("${spring.application.name:sharely}") String appName) {
        String title;
        String description;
        switch (appName) {
            case "sharely-core" -> {
                title = "Sharely Core API";
                description = "Ядро системы аренды оборудования Sharely: аутентификация, каталог, бронирование, "
                        + "продление, выкуп, выдача/приём, техосмотр, перемещения, ремонт, споры, отчёты и справочники.";
            }
            case "sharely-payment" -> {
                title = "Sharely Payment API";
                description = "Сервис платежей Sharely: интеграция со Stripe в тестовом режиме (или эмулятором), "
                        + "checkout, подтверждение тестовой картой, синхронизация, возвраты и webhook Stripe.";
            }
            case "sharely-rating" -> {
                title = "Sharely Rating API";
                description = "Сервис рейтинга и отзывов Sharely: история событий рейтинга, уровни доверия, "
                        + "ручная корректировка и отзывы клиентов.";
            }
            case "sharely-notify" -> {
                title = "Sharely Notify API";
                description = "Сервис уведомлений Sharely: личный кабинет уведомлений клиента, "
                        + "отметка прочтения и журнал отправленных уведомлений.";
            }
            default -> {
                title = "Sharely API (" + appName + ")";
                description = "REST API информационной системы аренды оборудования Sharely.";
            }
        }
        return new OpenAPI()
                .info(new Info()
                        .title(title)
                        .version("1.0.0")
                        .description(description))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH))
                .components(new Components()
                        .addSecuritySchemes(BEARER_AUTH, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT-токен из POST /api/auth/login (или /api/auth/register)")));
    }
}
