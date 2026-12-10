package com.thereserve.restaurant.dto;

import java.time.Instant;
import java.util.List;

public record ReservationResponse(
        String id,
        String name,
        String contact,
        int partySize,
        String date,
        String time,
        String restaurantId,
        String restaurantName,
        List<PreorderItemRequest> preorder,
        String specialRequests,
        Long tableId,
        String tableName,
        String status,
        Instant createdAt,
        String confirmationCode,
        String seatingPreference,
        String bookingSource,
        Instant checkedInAt,
        Instant seatingStartedAt,
        Instant seatingEndedAt,
        int durationMinutes
) {
}
