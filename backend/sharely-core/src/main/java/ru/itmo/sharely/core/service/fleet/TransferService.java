package ru.itmo.sharely.core.service.fleet;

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
        setIfPresent(request.status(), transfer::setStatus);
        transfer.setReason(request.reason());
        transfer.setCreatedBy(findOrNull(AppUser.class, request.createdById()));
        transfer.setSentBy(findOrNull(AppUser.class, request.sentById()));
        transfer.setReceivedBy(findOrNull(AppUser.class, request.receivedById()));
        transfer.setSentAt(request.sentAt());
        transfer.setReceivedAt(request.receivedAt());
    }
}
