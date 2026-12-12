package com.thereserve.restaurant.dto;

public record AvailabilitySlotResponse(
        String time,
        boolean available
) {
}
