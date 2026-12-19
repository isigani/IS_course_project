package ru.itmo.sharely.notify.service;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.notify.dto.NotificationDto;
import ru.itmo.sharely.notify.entity.Notification;

import java.util.Set;

@Service
public class NotificationService extends CrudService<Notification, Long, NotificationDto.Request, NotificationDto.Response> {

    static final Set<String> SECRET_TYPES = Set.of("PASSWORD_RESET", "EMAIL_CONFIRMATION");
    static final String HIDDEN_BODY = "[скрыто: письмо содержит одноразовую ссылку или код]";

    public NotificationService(EntityRepository repository) {
        super(repository, Notification.class, Notification::new, NotificationService::redacted);
    }

    static NotificationDto.Response redacted(Notification notification) {
        NotificationDto.Response response = NotificationDto.Response.from(notification);
        if (!SECRET_TYPES.contains(response.type())) {
            return response;
        }
        return new NotificationDto.Response(response.id(), response.userId(), response.channel(), response.type(),
                response.title(), HIDDEN_BODY, response.status(), response.createdAt(), response.readAt());
    }

    @Override
    protected void apply(Notification notification, NotificationDto.Request request) {
        notification.setUserId(request.userId());
        notification.setChannel(request.channel());
        notification.setType(request.type());
        notification.setTitle(request.title());
        notification.setBody(request.body());
        setIfPresent(request.status(), notification::setStatus);
        notification.setReadAt(request.readAt());
    }
}
