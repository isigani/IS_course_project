package ru.itmo.sharely.core.service.user;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.user.AppUserDto;
import ru.itmo.sharely.core.entity.user.AppUser;

@Service
public class AppUserService extends CrudService<AppUser, Long, AppUserDto.Request, AppUserDto.Response> {

    private final PasswordEncoder passwordEncoder;

    public AppUserService(EntityRepository repository, PasswordEncoder passwordEncoder) {
        super(repository, AppUser.class, AppUser::new, AppUserDto.Response::from);
        this.passwordEncoder = passwordEncoder;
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
