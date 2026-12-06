package ru.itmo.sharely.core.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.core.entity.Rental;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RentalRepository extends JpaRepository<Rental, Long> {

    Page<Rental> findByClient_IdOrderByIdDesc(Long clientId, Pageable pageable);

    boolean existsByClient_IdAndStatus(Long clientId, Rental.Status status);

    long countByClient_IdAndStatusIn(Long clientId, Collection<Rental.Status> statuses);

    List<Rental> findByPickupCodeAndStatusInOrderByStartDate(String pickupCode, Collection<Rental.Status> statuses);

    List<Rental> findByStatusOrderByActualReturnAt(Rental.Status status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Rental r WHERE r.id = :id")
    Optional<Rental> lockById(@Param("id") long id);

    @Query(value = """
            SELECT r.id FROM sharely_core.rental r
            WHERE r.status = 'AWAITING_PAYMENT'
              AND EXISTS (SELECT 1 FROM sharely_payment.payment p
                          WHERE p.rental_id = r.id AND p.type = 'RENT' AND p.status = 'SUCCEEDED')
            ORDER BY r.id""", nativeQuery = true)
    List<Long> findPaidAwaiting();

    @Query(value = """
            SELECT r.id FROM sharely_core.rental r
            WHERE r.status = 'CANCELLED'
              AND EXISTS (SELECT 1 FROM sharely_payment.payment p
                          WHERE p.rental_id = r.id AND p.type = 'RENT' AND p.status = 'SUCCEEDED'
                            AND NOT EXISTS (SELECT 1 FROM sharely_payment.payment x WHERE x.refund_of_id = p.id))
              AND NOT EXISTS (SELECT 1 FROM sharely_core.outbox_event e
                              WHERE e.target = 'PAYMENT' AND e.event_type = 'REFUND_PAYMENT'
                                AND e.payload ->> 'rental_id' = r.id::text)
            ORDER BY r.id""", nativeQuery = true)
    List<Long> findCancelledPaidWithoutRefund();

    @Query(value = """
            SELECT r.id FROM sharely_core.rental r
            WHERE r.status = 'CONFIRMED' AND r.start_date < CURRENT_DATE
            ORDER BY r.id""", nativeQuery = true)
    List<Long> findNoShows();

    @Query(value = """
            SELECT r.id FROM sharely_core.rental r
            WHERE r.status = 'ACTIVE' AND r.end_date < CURRENT_DATE
            ORDER BY r.id""", nativeQuery = true)
    List<Long> findOverdue();

    @Query(value = """
            SELECT r.id FROM sharely_core.rental r
            WHERE r.status = 'OVERDUE' AND r.end_date + :days < CURRENT_DATE
              AND NOT EXISTS (SELECT 1 FROM sharely_core.outbox_event e
                              WHERE e.target = 'RATING' AND e.payload ->> 'rental_id' = r.id::text
                                AND e.payload ->> 'event_type' = 'NOT_RETURNED')
            ORDER BY r.id""", nativeQuery = true)
    List<Long> findNotReturned(@Param("days") int days);

    @Query(value = """
            SELECT r.id FROM sharely_core.rental r
            WHERE r.status = 'ACTIVE' AND r.end_date BETWEEN CURRENT_DATE AND CURRENT_DATE + 1
              AND NOT EXISTS (SELECT 1 FROM sharely_core.outbox_event e
                              WHERE e.target = 'NOTIFY' AND e.event_type = 'RENTAL_ENDING'
                                AND e.payload ->> 'rental_id' = r.id::text
                                AND e.payload ->> 'end_date' = r.end_date::text)
            ORDER BY r.id""", nativeQuery = true)
    List<Long> findEndingSoon();

    @Query(value = """
            SELECT p.amount FROM sharely_payment.payment p
            WHERE p.rental_id = :rentalId AND p.type = 'RENT' AND p.status = 'SUCCEEDED'
            ORDER BY p.id DESC LIMIT 1""", nativeQuery = true)
    Optional<BigDecimal> paidRent(@Param("rentalId") long rentalId);

    default Rental getLocked(long id) {
        return lockById(id).orElseThrow(() -> ApiException.notFound("Rental", id));
    }
}
