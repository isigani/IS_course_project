package ru.itmo.sharely.core.service.operations;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.common.security.CurrentUser;
import ru.itmo.sharely.core.dto.fleet.TransferDto;
import ru.itmo.sharely.core.entity.user.AppUser;
import ru.itmo.sharely.core.entity.fleet.EquipmentUnit;
import ru.itmo.sharely.core.entity.catalog.PickupPoint;
import ru.itmo.sharely.core.entity.fleet.Transfer;
import ru.itmo.sharely.core.repository.user.StaffRepository;
import ru.itmo.sharely.core.repository.fleet.TransferRepository;
import ru.itmo.sharely.core.service.system.StaffNotices;

import java.time.OffsetDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class TransferFlowService {

    private static final EnumSet<Transfer.Status> ACTIVE = EnumSet.of(Transfer.Status.CREATED, Transfer.Status.SENT);

    private final TransferRepository transfers;
    private final StaffRepository staff;
    private final PointStaff pointStaff;
    private final StaffNotices notices;
    private final EntityManager entityManager;

    @Transactional(readOnly = true)
    public List<TransferDto.Response> mine() {
        return transfers.findByPoints(staff.pointsOf(CurrentUser.id()), ACTIVE).stream()
                .map(TransferDto.Response::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<TransferDto.Response> page(Pageable pageable) {
        return transfers.findAll(pageable).map(TransferDto.Response::from);
    }

    @Transactional(readOnly = true)
    public TransferDto.Response get(long transferId) {
        return transfers.findById(transferId).map(TransferDto.Response::from)
                .orElseThrow(() -> ApiException.notFound("Transfer", transferId));
    }

    public TransferDto.Response create(TransferDto.ManualRequest request) {
        EquipmentUnit unit = entityManager.find(EquipmentUnit.class, request.unitId());
        if (unit == null) {
            throw ApiException.notFound("EquipmentUnit", request.unitId());
        }
        PickupPoint target = entityManager.find(PickupPoint.class, request.toPointId());
        if (target == null || !target.getActive()) {
            throw ApiException.notFound("PickupPoint", request.toPointId());
        }
        Transfer transfer = new Transfer();
        transfer.setUnit(unit);
        transfer.setFromPoint(unit.getPoint());
        transfer.setToPoint(target);
        transfer.setReason(Transfer.Reason.MANUAL);
        transfer.setCreatedBy(entityManager.getReference(AppUser.class, CurrentUser.id()));
        entityManager.persist(transfer);
        flush(transfer, "Создано ручное перемещение");
        notify(transfer, List.of(transfer.getFromPoint().getId(), target.getId()), "TRANSFER_CREATED",
                "Новое перемещение", "Менеджер создал перемещение №" + transfer.getId() + ": "
                        + unit.getModel().getName() + " (" + unit.getInventoryNumber() + ") из пункта «"
                        + transfer.getFromPoint().getName() + "» в пункт «" + target.getName() + "»");
        return TransferDto.Response.from(transfer);
    }

    public TransferDto.Response send(long transferId) {
        Transfer transfer = transfers.getLocked(transferId);
        AppUser employee = pointStaff.currentAt(transfer.getFromPoint(), "отправка перемещения №" + transferId);
        move(transfer, Transfer.Status.CREATED, Transfer.Status.SENT);
        transfer.setSentBy(employee);
        transfer.setSentAt(OffsetDateTime.now());
        flush(transfer, "Перемещение отправлено");
        notify(transfer, List.of(transfer.getToPoint().getId()), "TRANSFER_SENT",
                "Перемещение в пути", "Единица " + transfer.getUnit().getInventoryNumber() + " отправлена из пункта «"
                        + transfer.getFromPoint().getName() + "». Примите ее и проверьте комплектность");
        return TransferDto.Response.from(transfer);
    }

    public TransferDto.Response receive(long transferId) {
        Transfer transfer = transfers.getLocked(transferId);
        AppUser employee = pointStaff.currentAt(transfer.getToPoint(), "прием перемещения №" + transferId);
        move(transfer, Transfer.Status.SENT, Transfer.Status.RECEIVED);
        transfer.setReceivedBy(employee);
        transfer.setReceivedAt(OffsetDateTime.now());
        flush(transfer, "Перемещение принято");
        return TransferDto.Response.from(transfer);
    }

    public TransferDto.Response cancel(long transferId) {
        Transfer transfer = transfers.getLocked(transferId);
        move(transfer, Transfer.Status.CREATED, Transfer.Status.CANCELLED);
        flush(transfer, "Перемещение отменено");
        notify(transfer, List.of(transfer.getFromPoint().getId(), transfer.getToPoint().getId()),
                "TRANSFER_CANCELLED", "Перемещение отменено",
                "Перемещение №" + transfer.getId() + " единицы " + transfer.getUnit().getInventoryNumber()
                        + " отменено менеджером, единица остается в пункте «" + transfer.getFromPoint().getName() + "»");
        return TransferDto.Response.from(transfer);
    }

    private static void move(Transfer transfer, Transfer.Status expected, Transfer.Status next) {
        if (transfer.getStatus() != expected) {
            throw ApiException.conflict("Перемещение №" + transfer.getId() + " в статусе " + transfer.getStatus()
                    + ", действие доступно в статусе " + expected);
        }
        transfer.setStatus(next);
    }

    private void notify(Transfer transfer, List<Long> pointIds, String type, String title, String body) {
        notices.points(pointIds, type, title, body, Map.of("transfer_id", transfer.getId()));
    }

    private void flush(Transfer transfer, String message) {
        entityManager.flush();
        entityManager.refresh(transfer.getUnit());
        log.atInfo()
                .addKeyValue("transferId", transfer.getId())
                .addKeyValue("unitId", transfer.getUnit().getId())
                .addKeyValue("status", transfer.getStatus())
                .addKeyValue("unitStatus", transfer.getUnit().getStatus())
                .addKeyValue("userId", CurrentUser.id())
                .log(message);
    }
}
