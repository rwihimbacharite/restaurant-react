package com.thereserve.restaurant.repository;

import com.thereserve.restaurant.model.RestaurantClosure;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface RestaurantClosureRepository extends JpaRepository<RestaurantClosure, Long> {
    List<RestaurantClosure> findByRestaurantIdAndStartsAtLessThanAndEndsAtGreaterThan(
            String restaurantId, LocalDateTime time, LocalDateTime time2);
}
