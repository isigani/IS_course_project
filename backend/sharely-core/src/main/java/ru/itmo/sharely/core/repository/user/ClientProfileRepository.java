package ru.itmo.sharely.core.repository.user;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.itmo.sharely.core.entity.user.ClientProfile;

import java.util.Optional;

public interface ClientProfileRepository extends JpaRepository<ClientProfile, Long> {

    Optional<ClientProfile> findByUser_Id(Long userId);

    boolean existsByPassportHashAndIdNot(String passportHash, Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM ClientProfile c WHERE c.user.id = :userId")
    Optional<ClientProfile> lockByUserId(@Param("userId") long userId);
}
