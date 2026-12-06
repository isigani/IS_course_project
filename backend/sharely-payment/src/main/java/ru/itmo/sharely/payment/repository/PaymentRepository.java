package ru.itmo.sharely.payment.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.payment.entity.Payment;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByIdempotencyKey(String idempotencyKey);

    Optional<Payment> findByStripePaymentId(String stripePaymentId);

    Optional<Payment> findFirstByRentalIdAndTypeAndStatusOrderByIdDesc(Long rentalId, Payment.Type type,
                                                                        Payment.Status status);

    @Query(value = """
            SELECT cp.user_id
            FROM sharely_core.rental r
            JOIN sharely_core.client_profile cp ON cp.id = r.client_id
            WHERE r.id = :rentalId""", nativeQuery = true)
    Optional<Long> findRentalOwner(@Param("rentalId") long rentalId);

    @Query(value = """
            SELECT p.*
            FROM sharely_payment.payment p
            JOIN sharely_core.rental r ON r.id = p.rental_id
            JOIN sharely_core.client_profile cp ON cp.id = r.client_id
            WHERE cp.user_id = :userId
            ORDER BY p.created_at DESC, p.id DESC""",
            countQuery = """
            SELECT COUNT(*)
            FROM sharely_payment.payment p
            JOIN sharely_core.rental r ON r.id = p.rental_id
            JOIN sharely_core.client_profile cp ON cp.id = r.client_id
            WHERE cp.user_id = :userId""",
            nativeQuery = true)
    Page<Payment> findByOwner(@Param("userId") long userId, Pageable pageable);

    default Payment getRequired(long id) {
        return findById(id).orElseThrow(() -> ApiException.notFound("Payment", id));
    }
}
