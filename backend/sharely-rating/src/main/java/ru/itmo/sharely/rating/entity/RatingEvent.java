package ru.itmo.sharely.rating.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "rating_event")
public class RatingEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "client_id", nullable = false)
    private Long clientId;

    @Column(name = "rental_id")
    private Long rentalId;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 14)
    private Type eventType;

    @Column(name = "delta", nullable = false)
    private Integer delta;

    @Column(name = "rating_after", nullable = false)
    private Integer ratingAfter;

    @Column(name = "comment", length = 500)
    private String comment;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    public enum Type {
        ON_TIME,
        LATE_CANCEL,
        NO_SHOW,
        OVERDUE,
        DIRT,
        MINOR_DAMAGE,
        MAJOR_DAMAGE,
        NOT_RETURNED,
        BUYOUT,
        MANUAL
    }
}
