package com.thereserve.restaurant.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import jakarta.validation.constraints.Pattern;

public record TableCreateRequest(
        @NotBlank @Size(max = 80) String name,
        @NotNull @Min(1) @Max(20) Integer capacity,
        @Pattern(regexp = "indoor|outdoor|bar") String location,
        @Pattern(regexp = "standard|booth|accessible|private") String type,
        @Size(max = 50) String restaurantId
) {
}
