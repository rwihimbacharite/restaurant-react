package com.thereserve.restaurant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfileUpdateRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 100) String phone,
        @Size(max = 1000) String dietaryPreferences,
        @Size(max = 1000) String allergies
) {
}
