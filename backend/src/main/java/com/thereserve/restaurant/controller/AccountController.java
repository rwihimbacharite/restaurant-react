package com.thereserve.restaurant.controller;

import com.thereserve.restaurant.dto.AccountProfileResponse;
import com.thereserve.restaurant.dto.DeleteAccountRequest;
import com.thereserve.restaurant.dto.FavoriteRestaurantsRequest;
import com.thereserve.restaurant.dto.PasswordChangeRequest;
import com.thereserve.restaurant.dto.ProfileUpdateRequest;
import com.thereserve.restaurant.dto.ReservationResponse;
import com.thereserve.restaurant.service.ReservationService;
import com.thereserve.restaurant.service.UserService;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/account")
public class AccountController {
    private final UserService userService;
    private final ReservationService reservationService;

    public AccountController(UserService userService, ReservationService reservationService) {
        this.userService = userService;
        this.reservationService = reservationService;
    }

    @GetMapping("/profile")
    public AccountProfileResponse profile(Authentication authentication) {
        return userService.getProfile(authentication.getName());
    }

    @PutMapping("/profile")
    public AccountProfileResponse updateProfile(
            Authentication authentication,
            @Valid @RequestBody ProfileUpdateRequest request
    ) {
        return userService.updateProfile(authentication.getName(), request);
    }

    @PutMapping("/favorites")
    public AccountProfileResponse updateFavorites(
            Authentication authentication,
            @Valid @RequestBody FavoriteRestaurantsRequest request
    ) {
        return userService.updateFavorites(authentication.getName(), request.restaurantIds());
    }

    @GetMapping("/reservations")
    public List<ReservationResponse> reservations(Authentication authentication) {
        return reservationService.getUserReservations(authentication.getName());
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(
            Authentication authentication,
            @Valid @RequestBody PasswordChangeRequest request
    ) {
        userService.changePassword(authentication.getName(), request.currentPassword(), request.newPassword());
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAccount(
            Authentication authentication,
            @Valid @RequestBody DeleteAccountRequest request,
            HttpServletRequest servletRequest
    ) {
        userService.deleteCurrentUser(authentication.getName(), request.currentPassword());
        if (servletRequest.getSession(false) != null) {
            servletRequest.getSession(false).invalidate();
        }
    }
}
