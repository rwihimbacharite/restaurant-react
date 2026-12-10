package com.thereserve.restaurant.controller;

import com.thereserve.restaurant.dto.ReservationCreateRequest;
import com.thereserve.restaurant.dto.ReservationHoldRequest;
import com.thereserve.restaurant.dto.ReservationHoldResponse;
import com.thereserve.restaurant.dto.ReservationResponse;
import com.thereserve.restaurant.dto.ReservationUpdateRequest;
import com.thereserve.restaurant.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse create(
            @Valid @RequestBody ReservationCreateRequest request,
            Authentication authentication
    ) {
        String userEmail = authentication == null || authentication instanceof AnonymousAuthenticationToken
                ? null
                : authentication.getName();
        return reservationService.create(request, userEmail);
    }

    @PostMapping("/hold")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationHoldResponse hold(@Valid @RequestBody ReservationHoldRequest request) {
        return reservationService.createHold(request);
    }

    @DeleteMapping("/hold/{token}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void releaseHold(@PathVariable String token) {
        reservationService.releaseHold(token);
    }

    @GetMapping("/{id}")
    public ReservationResponse getById(
            @PathVariable long id,
            Authentication authentication,
            @org.springframework.web.bind.annotation.RequestHeader(value = "X-Confirmation-Code", required = false)
            String confirmationCode
    ) {
        return reservationService.getById(id, authentication, confirmationCode);
    }

    @PutMapping("/{id}")
    public ReservationResponse update(
            @PathVariable long id,
            @Valid @RequestBody ReservationUpdateRequest request,
            Authentication authentication,
            @org.springframework.web.bind.annotation.RequestHeader(value = "X-Confirmation-Code", required = false)
            String confirmationCode
    ) {
        return reservationService.update(id, request, authentication, confirmationCode);
    }

    @PutMapping("/{id}/cancel")
    public ReservationResponse cancel(
            @PathVariable long id,
            Authentication authentication,
            @org.springframework.web.bind.annotation.RequestHeader(value = "X-Confirmation-Code", required = false)
            String confirmationCode
    ) {
        return reservationService.cancel(id, authentication, confirmationCode);
    }
}
