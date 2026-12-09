package ru.itmo.sharely.core.service.inspection;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.inspection.DamagePriceDto;
import ru.itmo.sharely.core.entity.inspection.DamagePrice;

@Service
public class DamagePriceService extends CrudService<DamagePrice, Long, DamagePriceDto.Request, DamagePriceDto.Response> {

    public DamagePriceService(EntityRepository repository) {
        super(repository, DamagePrice.class, DamagePrice::new, DamagePriceDto.Response::from);
    }

    @Override
    protected void apply(DamagePrice damagePrice, DamagePriceDto.Request request) {
        damagePrice.setName(request.name());
        damagePrice.setSeverity(request.severity());
        damagePrice.setAmount(request.amount());
        setIfPresent(request.active(), damagePrice::setActive);
    }
}
