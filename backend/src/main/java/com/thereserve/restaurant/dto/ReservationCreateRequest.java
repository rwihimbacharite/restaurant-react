package com.thereserve.restaurant.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record ReservationCreateRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 120) String contact,
        @NotNull @Min(1) @Max(20) Integer partySize,
        @NotNull LocalDate date,
        @NotNull LocalTime time,
        @Size(max = 50) String restaurantId,
        List<@Valid PreorderItemRequest> preorder,
        @Size(max = 1000) String specialRequests,
        @Size(max = 64) String holdToken,
        @Size(max = 40) String seatingPreference
) {
}
