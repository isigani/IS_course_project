package ru.itmo.sharely.core.service.user;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.user.ClientProfileDto;
import ru.itmo.sharely.core.entity.user.AppUser;
import ru.itmo.sharely.core.entity.user.ClientProfile;
import ru.itmo.sharely.core.service.system.OutboxPublisher;

@Service
public class ClientProfileService extends CrudService<ClientProfile, Long, ClientProfileDto.Request, ClientProfileDto.Response> {

    private final OutboxPublisher outbox;

    public ClientProfileService(EntityRepository repository, OutboxPublisher outbox) {
        super(repository, ClientProfile.class, ClientProfile::new, ClientProfileDto.Response::from);
        this.outbox = outbox;
    }

    @Override
    protected void apply(ClientProfile clientProfile, ClientProfileDto.Request request) {
        clientProfile.setUser(find(AppUser.class, request.userId()));
        clientProfile.setBirthDate(request.birthDate());
        setIfPresent(request.verification(), clientProfile::setVerification);
        clientProfile.setVerifiedBy(findOrNull(AppUser.class, request.verifiedById()));
        clientProfile.setVerifiedAt(request.verifiedAt());
        setIfPresent(request.rating(), clientProfile::setRating);
        setIfPresent(request.debt(), clientProfile::setDebt);
        clientProfile.setBookingBlockedUntil(request.bookingBlockedUntil());
        clientProfile.setPdConsentAt(request.pdConsentAt());
        if (clientProfile.getId() != null) {

            outbox.clientSync(clientProfile);
        }
    }
}
