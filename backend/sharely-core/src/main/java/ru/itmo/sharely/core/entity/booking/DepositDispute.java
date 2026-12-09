package ru.itmo.sharely.core.entity.booking;

import ru.itmo.sharely.core.entity.rental.Rental;
import ru.itmo.sharely.core.entity.user.AppUser;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "deposit_dispute")
public class DepositDispute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rental_id", nullable = false, updatable = false)
    private Rental rental;

    @Column(name = "reason", nullable = false, length = 2000)
    private String reason;

    @Column(name = "claimed_amount", nullable = false, precision = 12, scale = 2, updatable = false)
    private BigDecimal claimedAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 8)
    private Status status = Status.OPEN;

    @Column(name = "compensation", precision = 12, scale = 2)
    private BigDecimal compensation;

    @Column(name = "debt_written_off", precision = 12, scale = 2)
    private BigDecimal debtWrittenOff;

    @Column(name = "resolution", length = 2000)
    private String resolution;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resolved_by")
    private AppUser resolvedBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "resolved_at")
    private OffsetDateTime resolvedAt;

    public enum Status {
        OPEN, ACCEPTED, REJECTED
    }
}
