package ru.itmo.sharely.core.service.fleet;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import ru.itmo.sharely.common.Problems;
import ru.itmo.sharely.core.entity.fleet.EquipmentUnit;
import ru.itmo.sharely.core.entity.catalog.PickupPoint;
import ru.itmo.sharely.core.entity.fleet.Transfer;
import ru.itmo.sharely.core.repository.system.RuleRepository;
import ru.itmo.sharely.core.repository.fleet.TransferPlanRepository;
import ru.itmo.sharely.core.repository.fleet.TransferPlanRepository.Donor;
import ru.itmo.sharely.core.repository.fleet.TransferPlanRepository.Shortage;
import ru.itmo.sharely.core.service.system.StaffNotices;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
public class TransferPlanner {

    public static final int STALE_HOURS = 24;
    private static final String HORIZON_DAYS = "stock.horizon_days";
    private static final String MIN_DAYS = "transfer.min_days";

    private final TransferPlanRepository plan;
    private final RuleRepository rules;
    private final StaffNotices notices;
    private final EntityManager entityManager;
    private final TransactionTemplate transaction;

    public TransferPlanner(TransferPlanRepository plan, RuleRepository rules, StaffNotices notices,
                           EntityManager entityManager, PlatformTransactionManager transactionManager) {
        this.plan = plan;
        this.rules = rules;
        this.notices = notices;
        this.entityManager = entityManager;
        this.transaction = new TransactionTemplate(transactionManager);
        this.transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    public int planAll() {
        return plan(null, null);
    }

    public int planFor(long modelId, long pointId) {
        return plan(modelId, pointId);
    }

    public int remindStale() {
        int reminded = 0;
        for (Long transferId : plan.staleTransfers(STALE_HOURS)) {
            transaction.executeWithoutResult(status -> notices.managers("TRANSFER_STALE", "Перемещение не отправлено",
                    "Перемещение №" + transferId + " не отправлено за " + STALE_HOURS
                            + " ч. Проверьте пункт-отправитель или отмените перемещение",
                    Map.of("transfer_id", transferId)));
            reminded++;
        }
        return reminded;
    }

    private int plan(Long modelId, Long pointId) {
        int horizon = rules.integer(HORIZON_DAYS);
        int minDays = rules.integer(MIN_DAYS);
        List<Shortage> shortages = plan.shortages(horizon, modelId, pointId);
        int created = 0;
        for (Shortage shortage : shortages) {
            if (resolve(shortage, horizon, minDays)) {
                created++;
            }
        }
        log.atInfo()
                .addKeyValue("shortages", shortages.size())
                .addKeyValue("created", created)
                .log("Проверен минимальный запас пунктов");
        return created;
    }

    private boolean resolve(Shortage shortage, int horizon, int minDays) {
        try {
            return Boolean.TRUE.equals(transaction.execute(status -> {
                Optional<Donor> donor = plan.donor(shortage.modelId(), shortage.pointId(), horizon, minDays);
                if (donor.isEmpty()) {
                    reportShortage(shortage);
                    return false;
                }
                create(shortage, donor.get());
                return true;
            }));
        } catch (DataAccessException | PersistenceException e) {
            log.atWarn()
                    .addKeyValue("modelId", shortage.modelId())
                    .addKeyValue("pointId", shortage.pointId())
                    .addKeyValue("cause", Problems.databaseMessage(e))
                    .log("Перемещение не создано");
            return false;
        }
    }

    private void create(Shortage shortage, Donor donor) {
        Transfer transfer = new Transfer();
        transfer.setUnit(entityManager.getReference(EquipmentUnit.class, donor.unitId()));
        transfer.setFromPoint(entityManager.getReference(PickupPoint.class, donor.pointId()));
        transfer.setToPoint(entityManager.getReference(PickupPoint.class, shortage.pointId()));
        transfer.setReason(Transfer.Reason.AUTO);
        entityManager.persist(transfer);
        entityManager.flush();
        notices.points(List.of(donor.pointId(), shortage.pointId()), "TRANSFER_CREATED",
                "Новое перемещение",
                "Перемещение №" + transfer.getId() + ": " + shortage.modelName() + " (" + donor.inventoryNumber()
                        + ") из пункта «" + donor.pointName() + "» в пункт «" + shortage.pointName()
                        + "». Свободно " + shortage.free() + " при минимуме " + shortage.minStock(),
                Map.of("transfer_id", transfer.getId()));
        log.atInfo()
                .addKeyValue("transferId", transfer.getId())
                .addKeyValue("unitId", donor.unitId())
                .addKeyValue("fromPointId", donor.pointId())
                .addKeyValue("toPointId", shortage.pointId())
                .addKeyValue("free", shortage.free())
                .addKeyValue("minStock", shortage.minStock())
                .log("Создано автоматическое перемещение");
    }

    private void reportShortage(Shortage shortage) {
        if (plan.shortageReportedToday(shortage.modelId(), shortage.pointId())) {
            return;
        }
        notices.managers("STOCK_SHORTAGE", "Нехватка оборудования",
                "В пункте «" + shortage.pointName() + "» свободно " + shortage.free() + " ед. модели «"
                        + shortage.modelName() + "» при минимуме " + shortage.minStock()
                        + ", а излишка в других пунктах нет",
                Map.of("model_id", shortage.modelId(), "point_id", shortage.pointId()));
        log.atWarn()
                .addKeyValue("modelId", shortage.modelId())
                .addKeyValue("pointId", shortage.pointId())
                .addKeyValue("free", shortage.free())
                .addKeyValue("minStock", shortage.minStock())
                .log("Нехватка оборудования без излишка в других пунктах");
    }
}
