package ru.itmo.sharely.core.service.rental;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.rental.BuyoutDto;
import ru.itmo.sharely.core.entity.rental.Buyout;
import ru.itmo.sharely.core.entity.rental.Rental;

@Service
public class BuyoutService extends CrudService<Buyout, Long, BuyoutDto.Request, BuyoutDto.Response> {

    public BuyoutService(EntityRepository repository) {
        super(repository, Buyout.class, Buyout::new, BuyoutDto.Response::from);
    }

    @Override
    protected void apply(Buyout buyout, BuyoutDto.Request request) {
        buyout.setRental(find(Rental.class, request.rentalId()));
        buyout.setPrice(request.price());
        buyout.setRentCredit(request.rentCredit());
        buyout.setDepositCredit(request.depositCredit());
        setIfPresent(request.status(), buyout::setStatus);
    }
}
