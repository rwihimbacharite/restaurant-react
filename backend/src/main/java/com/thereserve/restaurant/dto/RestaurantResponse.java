package com.thereserve.restaurant.dto;

public record RestaurantResponse(
        String name,
        String openTime,
        String closeTime,
        int slotInterval,
        int diningDurationMinutes,
        int shortPartyDurationMinutes,
        int largePartyDurationMinutes,
        String timeZone
) {
}
