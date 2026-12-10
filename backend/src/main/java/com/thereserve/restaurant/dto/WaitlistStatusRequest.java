package com.thereserve.restaurant.dto;

import jakarta.validation.constraints.NotBlank;

public record WaitlistStatusRequest(@NotBlank String status) { }
