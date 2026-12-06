package ru.itmo.sharely.notify.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.itmo.sharely.notify.entity.Notification;

import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Page<Notification> findByUserIdAndChannelOrderByIdDesc(long userId, Notification.Channel channel, Pageable pageable);

    Optional<Notification> findByIdAndUserIdAndChannel(long id, long userId, Notification.Channel channel);

    long countByUserIdAndChannelAndReadAtIsNull(long userId, Notification.Channel channel);

    @Modifying
    @Query("""
            UPDATE Notification n SET n.status = ru.itmo.sharely.notify.entity.Notification.Status.READ,
                n.readAt = CURRENT_TIMESTAMP
            WHERE n.userId = :userId AND n.readAt IS NULL
              AND n.channel = ru.itmo.sharely.notify.entity.Notification.Channel.CABINET""")
    int readAll(@Param("userId") long userId);
}
