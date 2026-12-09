package ru.itmo.sharely.core.service.operations;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.common.security.CurrentUser;
import ru.itmo.sharely.core.dto.operations.RepairDto;
import ru.itmo.sharely.core.entity.user.AppUser;
import ru.itmo.sharely.core.entity.fleet.EquipmentUnit;
import ru.itmo.sharely.core.entity.inspection.Inspection;
import ru.itmo.sharely.core.entity.operations.Repair;
import ru.itmo.sharely.core.repository.operations.RepairRepository;
import ru.itmo.sharely.core.repository.user.StaffRepository;
import ru.itmo.sharely.core.service.system.StaffNotices;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class RepairService {

    private final RepairRepository repairs;
    private final StaffRepository staff;
    private final PointStaff pointStaff;
    private final StaffNotices notices;
    private final EntityManager entityManager;

    @Transactional(readOnly = true)
    public List<RepairDto.Response> open() {
        return repairs.findOpenAt(staff.pointsOf(CurrentUser.id())).stream()
                .map(repair -> RepairDto.Response.from(repair, List.of()))
                .toList();
    }

    public RepairDto.Response send(RepairDto.SendRequest request) {
        EquipmentUnit unit = entityManager.find(EquipmentUnit.class, request.unitId());
        if (unit == null) {
            throw ApiException.notFound("EquipmentUnit", request.unitId());
        }
        AppUser technician = pointStaff.currentAt(unit.getPoint(), "отправка единицы в ремонт");
        Repair repair = create(unit, null, technician, request.reason());
        return RepairDto.Response.from(repair, warnAboutBookings(unit));
    }

    public Repair fromInspection(Inspection inspection, String reason) {
        EquipmentUnit unit = inspection.getRental().getUnit();
        Repair repair = create(unit, inspection, entityManager.getReference(AppUser.class, CurrentUser.id()), reason);
        warnAboutBookings(unit);
        return repair;
    }

    public RepairDto.Response complete(long repairId, RepairDto.CompleteRequest request) {
        Repair repair = repairs.getLocked(repairId);
        if (repair.getReturnedAt() != null) {
            throw ApiException.conflict("Ремонт №" + repairId + " уже завершен");
        }
        repair.setReturnedBy(pointStaff.currentAt(repair.getUnit().getPoint(), "возврат единицы из ремонта"));
        repair.setReturnedAt(OffsetDateTime.now());
        repair.setCost(request.cost());
        repair.setWorkDone(request.workDone());
        flush(repair, "Единица возвращена из ремонта", request.cost());
        return RepairDto.Response.from(repair, List.of());
    }

    private Repair create(EquipmentUnit unit, Inspection inspection, AppUser technician, String reason) {
        Repair repair = new Repair();
        repair.setUnit(unit);
        repair.setInspection(inspection);
        repair.setSentBy(technician);
        repair.setReason(reason);
        entityManager.persist(repair);
        flush(repair, "Единица отправлена в ремонт", null);
        return repair;
    }

    private List<Long> warnAboutBookings(EquipmentUnit unit) {
        List<Long> affected = repairs.upcomingRentals(unit.getId());
        if (!affected.isEmpty()) {
            notices.managers("REPAIR_BOOKINGS", "Единица с бронями ушла в ремонт",
                    "Единица " + unit.getInventoryNumber() + " (" + unit.getModel().getName()
                            + ") отправлена в ремонт, а на нее есть брони " + affected
                            + ". Замените единицу или свяжитесь с клиентами",
                    Map.of("unit_id", unit.getId(), "rental_ids", affected));
        }
        return affected;
    }

    private void flush(Repair repair, String message, BigDecimal cost) {
        entityManager.flush();
        entityManager.refresh(repair.getUnit());
        log.atInfo()
                .addKeyValue("repairId", repair.getId())
                .addKeyValue("unitId", repair.getUnit().getId())
                .addKeyValue("unitStatus", repair.getUnit().getStatus())
                .addKeyValue("cost", cost)
                .addKeyValue("userId", CurrentUser.id())
                .log(message);
    }
}
