package ru.itmo.sharely.core.entity.user;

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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "client_profile")
public class ClientProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;

    @Column(name = "passport_encrypted")
    private byte[] passportEncrypted;

    @Column(name = "passport_hash", length = 64)
    private String passportHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification", nullable = false, length = 8)
    private Verification verification = Verification.NONE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verified_by")
    private AppUser verifiedBy;

    @Column(name = "verified_at")
    private OffsetDateTime verifiedAt;

    @Column(name = "rating", nullable = false)
    private Integer rating = 50;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trust_level_id", insertable = false, updatable = false)
    private TrustLevel trustLevel;

    @Column(name = "debt", nullable = false, precision = 12, scale = 2)
    private BigDecimal debt = BigDecimal.ZERO;

    @Column(name = "booking_blocked_until")
    private OffsetDateTime bookingBlockedUntil;

    @Column(name = "pd_consent_at", nullable = false)
    private OffsetDateTime pdConsentAt;

    public enum Verification {
        NONE, PENDING, VERIFIED
    }
}
