package com.thereserve.restaurant.dto;

import java.time.Instant;

public record ReviewResponse(Long id, String restaurantId, String customerName, int rating,
                             String comment, String status, String restaurantResponse, Instant createdAt) { }
