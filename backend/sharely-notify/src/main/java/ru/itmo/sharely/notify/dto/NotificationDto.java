package ru.itmo.sharely.notify.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ru.itmo.sharely.notify.entity.Notification;

import java.time.OffsetDateTime;

public final class NotificationDto {

    private NotificationDto() {
    }

    public record Request(
            @NotNull Long userId,
            @NotNull Notification.Channel channel,
            @NotBlank @Size(max = 40) String type,
            @NotBlank @Size(max = 200) String title,
            @NotBlank String body,
            Notification.Status status,
            OffsetDateTime readAt
    ) {
    }

    public record Unread(long count) {
    }

    public record Response(
            Long id,
            Long userId,
            Notification.Channel channel,
            String type,
            String title,
            String body,
            Notification.Status status,
            OffsetDateTime createdAt,
            OffsetDateTime readAt
    ) {

        public static Response from(Notification notification) {
            return new Response(
                    notification.getId(),
                    notification.getUserId(),
                    notification.getChannel(),
                    notification.getType(),
                    notification.getTitle(),
                    notification.getBody(),
                    notification.getStatus(),
                    notification.getCreatedAt(),
                    notification.getReadAt()
            );
        }
    }
}
