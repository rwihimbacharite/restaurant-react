package com.thereserve.restaurant.dto;

public record StaffReservationResponse(
        String id,
        String name,
        String contact,
        int partySize,
        String date,
        String time,
        String restaurantName,
        String specialRequests,
        Long tableId,
        String tableName,
        String status,
        String seatingPreference,
        String bookingSource,
        int durationMinutes
) {
}
