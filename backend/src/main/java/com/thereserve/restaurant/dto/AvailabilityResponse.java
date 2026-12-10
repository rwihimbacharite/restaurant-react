package com.thereserve.restaurant.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record AvailabilityResponse(
        String restaurantId,
        LocalDate date,
        int partySize,
        LocalTime requestedTime,
        boolean available,
        List<LocalTime> alternativeTimes
) {
}
