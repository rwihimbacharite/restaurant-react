package com.thereserve.restaurant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReviewModerationRequest(
        @NotBlank String status,
        @Size(max = 2000) String response
) { }
