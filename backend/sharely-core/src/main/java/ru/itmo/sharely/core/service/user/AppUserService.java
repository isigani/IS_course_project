package ru.itmo.sharely.core.service.user;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.user.AppUserDto;
import ru.itmo.sharely.core.entity.user.AppUser;
import ru.itmo.sharely.core.service.system.OutboxPublisher;

@Service
public class AppUserService extends CrudService<AppUser, Long, AppUserDto.Request, AppUserDto.Response> {

    private final PasswordEncoder passwordEncoder;
    private final OutboxPublisher outbox;

    public AppUserService(EntityRepository repository, PasswordEncoder passwordEncoder, OutboxPublisher outbox) {
        super(repository, AppUser.class, AppUser::new, AppUserDto.Response::from);
        this.passwordEncoder = passwordEncoder;
        this.outbox = outbox;
    }

    @Override
    @Transactional
    public AppUserDto.Response update(Long id, AppUserDto.Request request) {
        AppUser user = find(AppUser.class, id);
        AppUser.Role roleBefore = user.getRole();
        boolean blockedBefore = Boolean.TRUE.equals(user.getBlocked());
        AppUserDto.Response response = super.update(id, request);
        if (roleBefore != user.getRole() || blockedBefore != Boolean.TRUE.equals(user.getBlocked())) {

            outbox.userState(user, false);
        }
        return response;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        AppUser user = find(AppUser.class, id);
        outbox.userState(user, true);
        super.delete(id);
    }

    @Override
    public AppUserDto.Response create(AppUserDto.Request request) {
        if (request.password() == null || request.password().isBlank()) {
            throw ApiException.badRequest("Пароль обязателен");
        }
        return super.create(request);
    }

    @Override
    protected void apply(AppUser appUser, AppUserDto.Request request) {
        appUser.setFullName(request.fullName());
        appUser.setEmail(request.email());
        appUser.setPhone(request.phone());
        appUser.setRole(request.role());
        setIfPresent(request.emailVerified(), appUser::setEmailVerified);
        setIfPresent(request.blocked(), appUser::setBlocked);
        if (request.password() != null && !request.password().isBlank()) {
            appUser.setPasswordHash(passwordEncoder.encode(request.password()));
        }
    }
}
