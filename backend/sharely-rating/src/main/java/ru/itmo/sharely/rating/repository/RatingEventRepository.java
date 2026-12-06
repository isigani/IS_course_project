package ru.itmo.sharely.rating.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.itmo.sharely.rating.entity.RatingEvent;

public interface RatingEventRepository extends JpaRepository<RatingEvent, Long> {

    boolean existsByRentalIdAndEventType(Long rentalId, RatingEvent.Type eventType);

    Page<RatingEvent> findByClientIdOrderByIdDesc(Long clientId, Pageable pageable);
}
