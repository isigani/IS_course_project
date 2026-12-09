package ru.itmo.sharely.core.service.operations;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.common.security.CurrentUser;
import ru.itmo.sharely.core.entity.user.AppUser;
import ru.itmo.sharely.core.entity.catalog.PickupPoint;
import ru.itmo.sharely.core.repository.user.StaffRepository;

@Component
@RequiredArgsConstructor
public class PointStaff {

    private final StaffRepository staff;
    private final EntityRepository repository;

    public AppUser currentAt(PickupPoint point, String action) {
        if (!staff.worksAt(CurrentUser.id(), point.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Вы не работаете в пункте «" + point.getName() + "»: " + action);
        }
        return repository.findById(AppUser.class, CurrentUser.id())
                .orElseThrow(() -> ApiException.notFound("AppUser", CurrentUser.id()));
    }
}
