package ru.itmo.sharely.core.service.inspection;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.inspection.DamageItemDto;
import ru.itmo.sharely.core.entity.inspection.DamageItem;
import ru.itmo.sharely.core.entity.inspection.DamagePrice;
import ru.itmo.sharely.core.entity.inspection.Inspection;

@Service
public class DamageItemService extends CrudService<DamageItem, DamageItem.Key, DamageItemDto.Request, DamageItemDto.Response> {

    public DamageItemService(EntityRepository repository) {
        super(repository, DamageItem.class, DamageItem::new, DamageItemDto.Response::from);
    }

    @Override
    protected void apply(DamageItem damageItem, DamageItemDto.Request request) {
        if (damageItem.getId() == null) {
            damageItem.setId(new DamageItem.Key(request.inspectionId(), request.damagePriceId()));
            damageItem.setInspection(find(Inspection.class, request.inspectionId()));
            damageItem.setDamagePrice(find(DamagePrice.class, request.damagePriceId()));
        }
        setIfPresent(request.quantity(), damageItem::setQuantity);
        damageItem.setAmount(request.amount());
        damageItem.setPhotoUrl(request.photoUrl());
        damageItem.setComment(request.comment());
    }
}
