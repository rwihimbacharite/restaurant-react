package com.thereserve.restaurant.dto;

import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record FavoriteRestaurantsRequest(@NotNull Set<String> restaurantIds) {
}
