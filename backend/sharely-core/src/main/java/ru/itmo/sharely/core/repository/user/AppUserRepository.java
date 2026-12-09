package ru.itmo.sharely.core.repository.user;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.core.entity.user.AppUser;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhone(String phone);

    default AppUser getRequired(long id) {
        return findById(id).orElseThrow(() -> ApiException.notFound("AppUser", id));
    }
}
