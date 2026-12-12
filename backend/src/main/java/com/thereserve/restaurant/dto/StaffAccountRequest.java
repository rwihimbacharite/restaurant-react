package com.thereserve.restaurant.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StaffAccountRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Email @Size(max = 120) String email,
        @Size(max = 40) String phone,
        @NotBlank @Size(min = 8, max = 72) String password,
        @NotBlank String role,
        @Size(max = 50) String restaurantId
) { }
