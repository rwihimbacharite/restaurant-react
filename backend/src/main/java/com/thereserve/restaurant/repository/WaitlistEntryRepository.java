package com.thereserve.restaurant.repository;

import com.thereserve.restaurant.model.WaitlistEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WaitlistEntryRepository extends JpaRepository<WaitlistEntry, Long> {
    List<WaitlistEntry> findAllByOrderByCreatedAtAsc();
    List<WaitlistEntry> findByDateAndRestaurantIdAndStatusOrderByCreatedAtAsc(
            LocalDate date, String restaurantId, String status);
    Optional<WaitlistEntry> findByIdAndConfirmationCode(Long id, String confirmationCode);
}
