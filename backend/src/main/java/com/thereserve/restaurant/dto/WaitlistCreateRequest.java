package com.thereserve.restaurant.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record WaitlistCreateRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 120) String contact,
        @Size(max = 50) String restaurantId,
        @NotNull LocalDate date,
        @NotNull LocalTime time,
        @NotNull @Min(1) @Max(20) Integer partySize
) { }
