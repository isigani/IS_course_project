package ru.itmo.sharely.core.service;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.TrustLevelDto;
import ru.itmo.sharely.core.entity.TrustLevel;

@Service
public class TrustLevelService extends CrudService<TrustLevel, Integer, TrustLevelDto.Request, TrustLevelDto.Response> {

    public TrustLevelService(EntityRepository repository) {
        super(repository, TrustLevel.class, TrustLevel::new, TrustLevelDto.Response::from);
    }

    @Override
    protected void apply(TrustLevel trustLevel, TrustLevelDto.Request request) {
        if (trustLevel.getId() == null) {
            trustLevel.setId(request.id());
        }
        trustLevel.setCode(request.code());
        trustLevel.setName(request.name());
        trustLevel.setMinRating(request.minRating());
        trustLevel.setMaxRating(request.maxRating());
        trustLevel.setDepositCoef(request.depositCoef());
        trustLevel.setMaxDays(request.maxDays());
        trustLevel.setMaxActiveRentals(request.maxActiveRentals());
        trustLevel.setMaxCostClass(request.maxCostClass());
        if (request.discountPercent() != null) {
            trustLevel.setDiscountPercent(request.discountPercent());
        }
    }
}
