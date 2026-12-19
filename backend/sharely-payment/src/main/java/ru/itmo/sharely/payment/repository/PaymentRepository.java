package ru.itmo.sharely.payment.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.payment.entity.Payment;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByIdempotencyKey(String idempotencyKey);

    Optional<Payment> findByStripePaymentId(String stripePaymentId);

    List<Payment> findByRentalIdAndTypeAndStatus(Long rentalId, Payment.Type type, Payment.Status status);

    List<Payment> findByStatusAndTypeNotAndStripePaymentIdIsNotNullAndCreatedAtBefore(
            Payment.Status status, Payment.Type type, OffsetDateTime createdBefore);

    Optional<Payment> findFirstByRentalIdAndTypeAndStatusOrderByIdDesc(Long rentalId, Payment.Type type,
                                                                        Payment.Status status);

    @Query(value = """
            SELECT ro.user_id
            FROM rental_owner ro
            WHERE ro.rental_id = :rentalId""", nativeQuery = true)
    Optional<Long> findRentalOwner(@Param("rentalId") long rentalId);

    @Query(value = """
            SELECT p.*
            FROM payment p
            JOIN rental_owner ro ON ro.rental_id = p.rental_id
            WHERE ro.user_id = :userId
            ORDER BY p.created_at DESC, p.id DESC""",
            countQuery = """
            SELECT COUNT(*)
            FROM payment p
            JOIN rental_owner ro ON ro.rental_id = p.rental_id
            WHERE ro.user_id = :userId""",
            nativeQuery = true)
    Page<Payment> findByOwner(@Param("userId") long userId, Pageable pageable);

    default Payment getRequired(long id) {
        return findById(id).orElseThrow(() -> ApiException.notFound("Payment", id));
    }
}
