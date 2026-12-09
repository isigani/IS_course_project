package ru.itmo.sharely.core.repository.user;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.itmo.sharely.core.entity.user.PassportAccess;

public interface PassportAccessRepository extends JpaRepository<PassportAccess, Long> {

    Page<PassportAccess> findAllByOrderByIdDesc(Pageable pageable);

    Page<PassportAccess> findByClient_IdOrderByIdDesc(long clientId, Pageable pageable);
}
