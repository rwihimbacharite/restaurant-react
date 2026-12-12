package com.thereserve.restaurant.controller;

import com.thereserve.restaurant.dto.ReservationCreateRequest;
import com.thereserve.restaurant.dto.ReservationReportResponse;
import com.thereserve.restaurant.dto.ReservationResponse;
import com.thereserve.restaurant.dto.StaffDashboardResponse;
import com.thereserve.restaurant.dto.StatusUpdateRequest;
import com.thereserve.restaurant.dto.TableResponse;
import com.thereserve.restaurant.service.ApiException;
import com.thereserve.restaurant.service.ReservationService;
import com.thereserve.restaurant.service.UserService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Set;

@RestController
@RequestMapping("/api/staff")
public class StaffController {
    private final ReservationService reservationService;
    private final UserService userService;

    public StaffController(ReservationService reservationService, UserService userService) {
        this.reservationService = reservationService;
        this.userService = userService;
    }

    @GetMapping("/data")
    public StaffDashboardResponse getDashboardData(Authentication authentication) {
        return reservationService.getStaffDashboard(managerRestaurantId(authentication));
    }

    @GetMapping("/reports/reservations")
    public ReservationReportResponse getReport(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
                                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
                                               Authentication authentication) {
        requireManager(authentication);
        return reservationService.getReport(managerRestaurantId(authentication), start, end);
    }

    @PutMapping("/tables/{id}/status")
    public TableResponse updateTableStatus(
            @PathVariable long id,
            @Valid @RequestBody StatusUpdateRequest request,
            Authentication authentication) {
        requireManager(authentication);
        return reservationService.updateTableStatus(id, request.status(), managerRestaurantId(authentication));
    }

    @PostMapping("/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse createBooking(@Valid @RequestBody ReservationCreateRequest request,
                                             Authentication authentication) {
        String source = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_HOST")) ? "phone" : "walk_in";
        String restaurantId = managerRestaurantId(authentication);
        if (restaurantId != null && request.restaurantId() != null
                && !request.restaurantId().isBlank() && !restaurantId.equals(request.restaurantId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only book for your assigned restaurant");
        }
        ReservationCreateRequest scopedRequest = restaurantId == null ? request
                : new ReservationCreateRequest(request.name(), request.contact(), request.partySize(),
                        request.date(), request.time(), restaurantId, request.preorder(), request.specialRequests(),
                        request.holdToken(), request.seatingPreference());
        return reservationService.create(scopedRequest, null, source);
    }

    @PutMapping("/reservations/{id}/status")
    public ReservationResponse updateStatus(@PathVariable long id, @Valid @RequestBody StatusUpdateRequest request,
                                            Authentication authentication) {
        return reservationService.updateStaffReservationStatus(id, request.status(), managerRestaurantId(authentication));
    }

    private String managerRestaurantId(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_MANAGER"))
                ? userService.getManagerRestaurantId(authentication.getName())
                : null;
    }

    private void requireManager(Authentication authentication) {
        boolean manager = authentication.getAuthorities().stream()
                .anyMatch(authority -> Set.of("ROLE_MANAGER", "ROLE_ADMIN").contains(authority.getAuthority()));
        if (!manager) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Manager access is required");
        }
    }
}
