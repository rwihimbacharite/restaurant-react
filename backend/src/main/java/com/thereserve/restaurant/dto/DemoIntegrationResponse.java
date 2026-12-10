package com.thereserve.restaurant.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record DemoIntegrationResponse(Long id, String channel, String actor, String recipient,
                                      String paymentMethod, BigDecimal amount, String message,
                                      String externalReference, String status, boolean simulated,
                                      String provider, Instant createdAt) { }
