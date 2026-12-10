package com.thereserve.restaurant.repository;

import com.thereserve.restaurant.model.RestaurantReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RestaurantReviewRepository extends JpaRepository<RestaurantReview, Long> {
    List<RestaurantReview> findByRestaurantIdAndStatusOrderByCreatedAtDesc(String restaurantId, String status);
}
