package ru.itmo.sharely.core.service.booking;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.common.security.CurrentUser;
import ru.itmo.sharely.core.dto.booking.DisputeDto;
import ru.itmo.sharely.core.entity.user.AppUser;
import ru.itmo.sharely.core.entity.user.ClientProfile;
import ru.itmo.sharely.core.entity.booking.DepositDispute;
import ru.itmo.sharely.core.entity.rental.Rental;
import ru.itmo.sharely.core.repository.booking.DisputeRepository;
import ru.itmo.sharely.core.service.system.StaffNotices;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class DisputeService {

    private final DisputeRepository disputes;
    private final ClientRentals clientRentals;
    private final RentalEvents events;
    private final StaffNotices notices;
    private final EntityManager entityManager;

    public DisputeDto.Response open(long rentalId, DisputeDto.OpenRequest request) {
        Rental rental = clientRentals.lockOwned(rentalId);
        if (disputes.findByRental_Id(rentalId).isPresent()) {
            throw ApiException.conflict("Спор по аренде №" + rentalId + " уже открыт");
        }
        DepositDispute dispute = new DepositDispute();
        dispute.setRental(rental);
        dispute.setClaimedAmount(request.claimedAmount());
        dispute.setReason(request.reason());
        disputes.saveAndFlush(dispute);
        notices.managers("DISPUTE_OPENED", "Новый спор по залогу",
                "Клиент " + rental.getClient().getUser().getFullName() + " оспаривает удержание по аренде №"
                        + rentalId + " и просит вернуть " + request.claimedAmount() + " ₽",
                Map.of("dispute_id", dispute.getId(), "rental_id", rentalId));
        log(dispute, "Открыт спор по удержанию из залога");
        return view(dispute);
    }

    @Transactional(readOnly = true)
    public DisputeDto.Response mine(long rentalId) {
        clientRentals.owned(rentalId);
        return disputes.findByRental_Id(rentalId).map(this::view)
                .orElseThrow(() -> ApiException.notFound("DepositDispute", "rental " + rentalId));
    }

    @Transactional(readOnly = true)
    public Page<DisputeDto.Response> list(DepositDispute.Status status, Pageable pageable) {
        return disputes.findByStatusOrderByCreatedAt(status, pageable).map(this::view);
    }

    public DisputeDto.Response resolve(long disputeId, DisputeDto.ResolveRequest request) {
        DepositDispute dispute = disputes.getLocked(disputeId);
        if (dispute.getStatus() != DepositDispute.Status.OPEN) {
            throw ApiException.conflict("Спор №" + disputeId + " уже рассмотрен");
        }
        if (request.accepted() && request.compensation().compareTo(dispute.getClaimedAmount()) > 0) {
            throw ApiException.conflict("Компенсация больше суммы, которую просит клиент ("
                    + dispute.getClaimedAmount() + " ₽)");
        }
        Rental rental = dispute.getRental();
        BigDecimal writtenOff = request.accepted() ? writeOffDebt(rental, request.compensation()) : null;
        dispute.setStatus(request.accepted() ? DepositDispute.Status.ACCEPTED : DepositDispute.Status.REJECTED);
        dispute.setCompensation(request.compensation());
        dispute.setDebtWrittenOff(writtenOff);
        dispute.setResolution(request.resolution());
        dispute.setResolvedBy(entityManager.getReference(AppUser.class, CurrentUser.id()));
        dispute.setResolvedAt(OffsetDateTime.now());
        if (request.accepted()) {
            events.refund(rental, refundOf(dispute));
        }
        disputes.flush();
        events.notifyClient(rental, "DISPUTE_RESOLVED", "Спор по залогу рассмотрен", request.accepted()
                ? "Спор по аренде №" + rental.getId() + " удовлетворен: компенсация " + dispute.getCompensation()
                        + " ₽, из них списано задолженности " + dispute.getDebtWrittenOff() + " ₽, к возврату на карту "
                        + refundOf(dispute) + " ₽. " + request.resolution()
                : "Спор по аренде №" + rental.getId() + " отклонен. " + request.resolution(),
                Map.of("dispute_id", disputeId));
        log(dispute, "Спор по удержанию рассмотрен");
        return view(dispute);
    }

    private BigDecimal writeOffDebt(Rental rental, BigDecimal compensation) {
        ClientProfile client = rental.getClient();
        entityManager.refresh(client, LockModeType.PESSIMISTIC_WRITE);
        BigDecimal rentalDebt = disputes.deduction(rental.getId()).subtract(rental.getDepositAmount())
                .max(BigDecimal.ZERO);
        BigDecimal writtenOff = compensation.min(rentalDebt).min(client.getDebt());
        client.setDebt(client.getDebt().subtract(writtenOff));
        return writtenOff;
    }

    private static BigDecimal refundOf(DepositDispute dispute) {
        return dispute.getCompensation() == null ? null : dispute.getCompensation().subtract(dispute.getDebtWrittenOff());
    }

    private DisputeDto.Response view(DepositDispute dispute) {
        Rental rental = dispute.getRental();
        return new DisputeDto.Response(dispute.getId(), rental.getId(), rental.getClient().getUser().getFullName(),
                rental.getUnit().getModel().getName(), rental.getDepositAmount(), disputes.deduction(rental.getId()),
                dispute.getClaimedAmount(), dispute.getReason(), dispute.getStatus(), dispute.getCompensation(),
                dispute.getDebtWrittenOff(), refundOf(dispute), dispute.getResolution(), dispute.getCreatedAt(),
                dispute.getResolvedAt());
    }

    private static void log(DepositDispute dispute, String message) {
        log.atInfo()
                .addKeyValue("disputeId", dispute.getId())
                .addKeyValue("rentalId", dispute.getRental().getId())
                .addKeyValue("status", dispute.getStatus())
                .addKeyValue("claimed", dispute.getClaimedAmount())
                .addKeyValue("compensation", dispute.getCompensation())
                .addKeyValue("userId", CurrentUser.id())
                .log(message);
    }
}
