package ru.itmo.sharely.core.service;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.DamageItemDto;
import ru.itmo.sharely.core.entity.DamageItem;
import ru.itmo.sharely.core.entity.DamagePrice;
import ru.itmo.sharely.core.entity.Inspection;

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
        if (request.quantity() != null) {
            damageItem.setQuantity(request.quantity());
        }
        damageItem.setAmount(request.amount());
        damageItem.setPhotoUrl(request.photoUrl());
        damageItem.setComment(request.comment());
    }
}
