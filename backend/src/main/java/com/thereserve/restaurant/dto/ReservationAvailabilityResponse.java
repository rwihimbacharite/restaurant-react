package com.thereserve.restaurant.dto;

public record ReservationAvailabilityResponse(
        String date,
        String time,
        String restaurantId,
        Long tableId,
        String status,
        int durationMinutes
) {
}
