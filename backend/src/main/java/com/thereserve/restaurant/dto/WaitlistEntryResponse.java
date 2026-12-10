package com.thereserve.restaurant.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

public record WaitlistEntryResponse(Long id, String name, String contact, String restaurantId,
                                    LocalDate date, LocalTime time, int partySize, String status,
                                    String confirmationCode, Instant offerExpiresAt, Instant createdAt) { }
