package ru.itmo.sharely.core.repository.operations;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.core.entity.operations.Repair;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RepairRepository extends JpaRepository<Repair, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Repair r WHERE r.id = :id")
    Optional<Repair> lockById(@Param("id") long id);

    @Query("""
            SELECT r FROM Repair r JOIN FETCH r.unit u JOIN FETCH u.model
            WHERE r.returnedAt IS NULL AND u.point.id IN :points
            ORDER BY r.sentAt""")
    List<Repair> findOpenAt(@Param("points") Collection<Long> points);

    @Query(value = """
            SELECT r.id FROM rental r
            WHERE r.unit_id = :unitId AND r.status IN ('AWAITING_PAYMENT', 'CONFIRMED')
            ORDER BY r.start_date""", nativeQuery = true)
    List<Long> upcomingRentals(@Param("unitId") long unitId);

    default Repair getLocked(long id) {
        return lockById(id).orElseThrow(() -> ApiException.notFound("Repair", id));
    }
}
