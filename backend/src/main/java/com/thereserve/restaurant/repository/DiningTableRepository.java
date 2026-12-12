package com.thereserve.restaurant.repository;

import com.thereserve.restaurant.model.DiningTable;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface DiningTableRepository extends JpaRepository<DiningTable, Long> {
    List<DiningTable> findAllByOrderByIdAsc();
    List<DiningTable> findByRestaurantIdOrderByIdAsc(String restaurantId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select diningTable from DiningTable diningTable order by diningTable.id")
    List<DiningTable> findAllForBookingUpdate();

    Optional<DiningTable> findByNameIgnoreCase(String name);
}
