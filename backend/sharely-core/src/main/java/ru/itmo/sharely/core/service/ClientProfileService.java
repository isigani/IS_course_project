package ru.itmo.sharely.core.service;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.ClientProfileDto;
import ru.itmo.sharely.core.entity.AppUser;
import ru.itmo.sharely.core.entity.ClientProfile;

@Service
public class ClientProfileService extends CrudService<ClientProfile, Long, ClientProfileDto.Request, ClientProfileDto.Response> {

    public ClientProfileService(EntityRepository repository) {
        super(repository, ClientProfile.class, ClientProfile::new, ClientProfileDto.Response::from);
    }

    @Override
    protected void apply(ClientProfile clientProfile, ClientProfileDto.Request request) {
        clientProfile.setUser(find(AppUser.class, request.userId()));
        clientProfile.setBirthDate(request.birthDate());
        if (request.verification() != null) {
            clientProfile.setVerification(request.verification());
        }
        clientProfile.setVerifiedBy(request.verifiedById() != null ? find(AppUser.class, request.verifiedById()) : null);
        clientProfile.setVerifiedAt(request.verifiedAt());
        if (request.rating() != null) {
            clientProfile.setRating(request.rating());
        }
        if (request.debt() != null) {
            clientProfile.setDebt(request.debt());
        }
        clientProfile.setBookingBlockedUntil(request.bookingBlockedUntil());
        clientProfile.setPdConsentAt(request.pdConsentAt());
    }
}
