package com.thereserve.restaurant.repository;

import com.thereserve.restaurant.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findAllByOrderByDateAscTimeAsc();

    List<Reservation> findByDate(LocalDate date);

    List<Reservation> findByUser_IdOrderByDateDescTimeDesc(Long userId);

    List<Reservation> findByDateBetweenOrderByDateAscTimeAsc(LocalDate start, LocalDate end);
}
