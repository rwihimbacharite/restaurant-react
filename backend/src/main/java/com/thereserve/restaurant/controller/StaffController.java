package com.thereserve.restaurant.controller;

import com.thereserve.restaurant.dto.ReservationCreateRequest;
import com.thereserve.restaurant.dto.ReservationResponse;
import com.thereserve.restaurant.dto.StatusUpdateRequest;
import com.thereserve.restaurant.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/staff")
public class StaffController {
    private final ReservationService reservationService;

    public StaffController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping("/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse createBooking(@Valid @RequestBody ReservationCreateRequest request,
                                             Authentication authentication) {
        String source = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_HOST")) ? "phone" : "walk_in";
        return reservationService.create(request, null, source);
    }

    @PutMapping("/reservations/{id}/status")
    public ReservationResponse updateStatus(@PathVariable long id, @Valid @RequestBody StatusUpdateRequest request) {
        return reservationService.updateStatus(id, request.status());
    }
}
