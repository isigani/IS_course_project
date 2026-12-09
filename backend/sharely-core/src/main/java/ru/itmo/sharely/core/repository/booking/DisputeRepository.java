package ru.itmo.sharely.core.repository.booking;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.core.entity.booking.DepositDispute;

import java.math.BigDecimal;
import java.util.Optional;

public interface DisputeRepository extends JpaRepository<DepositDispute, Long> {

    Optional<DepositDispute> findByRental_Id(long rentalId);

    Page<DepositDispute> findByStatusOrderByCreatedAt(DepositDispute.Status status, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM DepositDispute d WHERE d.id = :id")
    Optional<DepositDispute> lockById(@Param("id") long id);

    @Query(value = "SELECT rental_deduction(:rentalId)", nativeQuery = true)
    BigDecimal deduction(@Param("rentalId") long rentalId);

    default DepositDispute getLocked(long id) {
        return lockById(id).orElseThrow(() -> ApiException.notFound("DepositDispute", id));
    }
}
