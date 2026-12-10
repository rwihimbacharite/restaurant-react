package com.thereserve.restaurant.dto;

import java.time.Instant;
import java.time.LocalDateTime;

public record RestaurantClosureResponse(Long id, String restaurantId, LocalDateTime startsAt,
                                        LocalDateTime endsAt, String reason, Instant createdAt) { }
