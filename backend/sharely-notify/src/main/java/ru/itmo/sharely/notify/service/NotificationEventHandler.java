package ru.itmo.sharely.notify.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.common.events.EventHandler;
import ru.itmo.sharely.common.events.IncomingEvent;
import ru.itmo.sharely.notify.entity.Notification;

import java.util.Locale;

@Slf4j
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
@RequiredArgsConstructor
public class NotificationEventHandler implements EventHandler {

    private final EntityRepository repository;
    private final EmailSender mail;

    @Override
    public boolean supports(String type) {
        return true;
    }

    @Override
    public void handle(IncomingEvent event) {
        Notification notification = new Notification();
        notification.setUserId(event.number("user_id"));
        notification.setChannel(channel(event));
        notification.setType(event.type());
        notification.setTitle(event.text("title"));
        notification.setBody(event.text("body"));
        if (notification.getChannel() == Notification.Channel.EMAIL) {

            String email = event.text("email", null);
            boolean sent = email != null ? mail.send(email, notification.getTitle(), notification.getBody())
                    : !mail.enabled();

            notification.setStatus(sent ? Notification.Status.SENT : Notification.Status.FAILED);
            log.atInfo()
                    .addKeyValue("userId", notification.getUserId())
                    .addKeyValue("notificationType", event.type())
                    .addKeyValue("status", notification.getStatus())
                    .log("Письмо обработано");
        }
        repository.save(notification);
    }

    private static Notification.Channel channel(IncomingEvent event) {
        Object value = event.payload().getOrDefault("channel", Notification.Channel.CABINET.name());
        try {
            return Notification.Channel.valueOf(String.valueOf(value).toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw EventHandler.rejected("Неизвестный канал уведомления: " + value);
        }
    }
}
