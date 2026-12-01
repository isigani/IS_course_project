package ru.itmo.sharely.core.service;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.DamagePriceDto;
import ru.itmo.sharely.core.entity.DamagePrice;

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
        if (request.active() != null) {
            damagePrice.setActive(request.active());
        }
    }
}
