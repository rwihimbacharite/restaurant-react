package com.thereserve.restaurant.dto;

import java.time.Instant;

public record ReservationHoldResponse(String token, Instant expiresAt, String tableName) {
}
