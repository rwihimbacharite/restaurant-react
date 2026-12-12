package com.thereserve.restaurant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StaffRestaurantAssignmentRequest(
        @NotBlank @Size(max = 50) String restaurantId
) {
}
