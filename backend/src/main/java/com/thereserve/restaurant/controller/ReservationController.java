package com.thereserve.restaurant.controller;

import com.thereserve.restaurant.dto.ReservationCreateRequest;
import com.thereserve.restaurant.dto.ReservationResponse;
import com.thereserve.restaurant.dto.ReservationUpdateRequest;
import com.thereserve.restaurant.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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

    @GetMapping("/{id}")
    public ReservationResponse getById(@PathVariable long id) {
        return reservationService.getById(id);
    }

    @PutMapping("/{id}")
    public ReservationResponse update(@PathVariable long id, @Valid @RequestBody ReservationUpdateRequest request) {
        return reservationService.update(id, request);
    }

    @PutMapping("/{id}/cancel")
    public ReservationResponse cancel(@PathVariable long id) {
        return reservationService.cancel(id);
    }
}
