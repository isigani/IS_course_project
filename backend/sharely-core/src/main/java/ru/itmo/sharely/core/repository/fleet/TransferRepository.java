package ru.itmo.sharely.core.repository.fleet;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.core.entity.fleet.Transfer;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TransferRepository extends JpaRepository<Transfer, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Transfer t WHERE t.id = :id")
    Optional<Transfer> lockById(@Param("id") long id);

    @Query("""
            SELECT t FROM Transfer t
            WHERE t.status IN :statuses AND (t.fromPoint.id IN :points OR t.toPoint.id IN :points)
            ORDER BY t.id""")
    List<Transfer> findByPoints(@Param("points") Collection<Long> points,
                                @Param("statuses") Collection<Transfer.Status> statuses);

    default Transfer getLocked(long id) {
        return lockById(id).orElseThrow(() -> ApiException.notFound("Transfer", id));
    }
}
