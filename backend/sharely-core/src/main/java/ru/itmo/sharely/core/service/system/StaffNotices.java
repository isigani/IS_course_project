package ru.itmo.sharely.core.service.system;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.itmo.sharely.core.repository.user.StaffRepository;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class StaffNotices {

    private final StaffRepository staff;
    private final OutboxPublisher outbox;

    public void points(List<Long> pointIds, String type, String title, String body, Map<String, Object> extra) {
        Set<Long> users = new LinkedHashSet<>();
        pointIds.forEach(pointId -> users.addAll(staff.employeesAt(pointId)));
        outbox.notifyAll(users, type, title, body, extra);
    }

    public void managers(String type, String title, String body, Map<String, Object> extra) {
        outbox.notifyAll(staff.managers(), type, title, body, extra);
    }
}
