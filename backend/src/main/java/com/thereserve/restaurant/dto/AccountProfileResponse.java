package com.thereserve.restaurant.dto;

import java.util.Set;

public record AccountProfileResponse(
        UserResponse user,
        String dietaryPreferences,
        String allergies,
        Set<String> favoriteRestaurantIds
) {
}
