package ru.itmo.sharely.notify.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.common.security.CurrentUser;
import ru.itmo.sharely.notify.dto.NotificationDto;
import ru.itmo.sharely.notify.entity.Notification;
import ru.itmo.sharely.notify.repository.NotificationRepository;

import java.time.OffsetDateTime;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class CabinetService {

    private static final Notification.Channel CABINET = Notification.Channel.CABINET;

    private final NotificationRepository notifications;

    @Transactional(readOnly = true)
    public Page<NotificationDto.Response> mine(Pageable pageable) {
        return notifications.findByUserIdAndChannelOrderByIdDesc(CurrentUser.id(), CABINET, pageable)
                .map(NotificationDto.Response::from);
    }

    @Transactional(readOnly = true)
    public NotificationDto.Unread unread() {
        return new NotificationDto.Unread(notifications.countByUserIdAndChannelAndReadAtIsNull(CurrentUser.id(), CABINET));
    }

    public NotificationDto.Response read(long id) {
        Notification notification = notifications.findByIdAndUserIdAndChannel(id, CurrentUser.id(), CABINET)
                .orElseThrow(() -> ApiException.notFound("Notification", id));
        if (notification.getReadAt() == null) {
            notification.setStatus(Notification.Status.READ);
            notification.setReadAt(OffsetDateTime.now());
        }
        return NotificationDto.Response.from(notification);
    }

    public NotificationDto.Unread readAll() {
        int read = notifications.readAll(CurrentUser.id());
        log.atInfo().addKeyValue("read", read).log("Уведомления отмечены прочитанными");
        return new NotificationDto.Unread(0);
    }
}
