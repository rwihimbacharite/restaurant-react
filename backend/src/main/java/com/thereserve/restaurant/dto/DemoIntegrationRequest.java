package com.thereserve.restaurant.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record DemoIntegrationRequest(
        @Size(max = 160) String recipient,
        @Size(max = 30) String paymentMethod,
        @DecimalMin(value = "0.01", message = "Amount must be positive") BigDecimal amount,
        @Size(max = 1000) String message,
        @Size(max = 120) String externalReference
) { }
