package ru.itmo.sharely.rating.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.itmo.sharely.rating.entity.Review;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    boolean existsByRentalIdAndHiddenFalse(Long rentalId);
}
