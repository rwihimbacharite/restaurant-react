package com.thereserve.restaurant.repository;

import com.thereserve.restaurant.model.ReservationHold;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ReservationHoldRepository extends JpaRepository<ReservationHold, Long> {
    Optional<ReservationHold> findByTokenAndStatus(String token, String status);
    List<ReservationHold> findByStatusAndExpiresAtBefore(String status, Instant expiresAt);
}
