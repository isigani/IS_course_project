package ru.itmo.sharely.core.service;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.TransferDto;
import ru.itmo.sharely.core.entity.AppUser;
import ru.itmo.sharely.core.entity.EquipmentUnit;
import ru.itmo.sharely.core.entity.PickupPoint;
import ru.itmo.sharely.core.entity.Transfer;

@Service
public class TransferService extends CrudService<Transfer, Long, TransferDto.Request, TransferDto.Response> {

    public TransferService(EntityRepository repository) {
        super(repository, Transfer.class, Transfer::new, TransferDto.Response::from);
    }

    @Override
    protected void apply(Transfer transfer, TransferDto.Request request) {
        transfer.setUnit(find(EquipmentUnit.class, request.unitId()));
        transfer.setFromPoint(find(PickupPoint.class, request.fromPointId()));
        transfer.setToPoint(find(PickupPoint.class, request.toPointId()));
        if (request.status() != null) {
            transfer.setStatus(request.status());
        }
        transfer.setReason(request.reason());
        transfer.setCreatedBy(request.createdById() != null ? find(AppUser.class, request.createdById()) : null);
        transfer.setSentBy(request.sentById() != null ? find(AppUser.class, request.sentById()) : null);
        transfer.setReceivedBy(request.receivedById() != null ? find(AppUser.class, request.receivedById()) : null);
        transfer.setSentAt(request.sentAt());
        transfer.setReceivedAt(request.receivedAt());
    }
}
