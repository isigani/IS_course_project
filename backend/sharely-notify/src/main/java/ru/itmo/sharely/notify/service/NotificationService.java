package ru.itmo.sharely.notify.service;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.notify.dto.NotificationDto;
import ru.itmo.sharely.notify.entity.Notification;

@Service
public class NotificationService extends CrudService<Notification, Long, NotificationDto.Request, NotificationDto.Response> {

    public NotificationService(EntityRepository repository) {
        super(repository, Notification.class, Notification::new, NotificationDto.Response::from);
    }

    @Override
    protected void apply(Notification notification, NotificationDto.Request request) {
        notification.setUserId(request.userId());
        notification.setChannel(request.channel());
        notification.setType(request.type());
        notification.setTitle(request.title());
        notification.setBody(request.body());
        if (request.status() != null) {
            notification.setStatus(request.status());
        }
        notification.setReadAt(request.readAt());
    }
}
