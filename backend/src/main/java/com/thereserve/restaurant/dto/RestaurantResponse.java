package com.thereserve.restaurant.dto;

public record RestaurantResponse(
        String name,
        String openTime,
        String closeTime,
        int slotInterval,
        int diningDurationMinutes,
        String timeZone
) {
}
