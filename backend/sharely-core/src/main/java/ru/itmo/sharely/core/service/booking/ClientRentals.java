package ru.itmo.sharely.core.service.booking;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.common.security.CurrentUser;
import ru.itmo.sharely.core.entity.user.ClientProfile;
import ru.itmo.sharely.core.entity.rental.Rental;
import ru.itmo.sharely.core.repository.user.ClientProfileRepository;
import ru.itmo.sharely.core.repository.rental.RentalRepository;

@Component
@RequiredArgsConstructor
public class ClientRentals {

    private final ClientProfileRepository clients;
    private final RentalRepository rentals;

    public ClientProfile currentClient() {
        return clients.findByUser_Id(CurrentUser.id())
                .orElseThrow(() -> ApiException.notFound("ClientProfile", "user " + CurrentUser.id()));
    }

    public ClientProfile lockCurrentClient() {
        return clients.lockByUserId(CurrentUser.id())
                .orElseThrow(() -> ApiException.notFound("ClientProfile", "user " + CurrentUser.id()));
    }

    public Rental owned(long rentalId) {
        return owned(rentals.findById(rentalId).orElseThrow(() -> ApiException.notFound("Rental", rentalId)));
    }

    public Rental lockOwned(long rentalId) {
        return owned(rentals.getLocked(rentalId));
    }

    private static Rental owned(Rental rental) {
        if (!rental.getClient().getUser().getId().equals(CurrentUser.id())) {
            throw ApiException.notFound("Rental", rental.getId());
        }
        return rental;
    }
}
