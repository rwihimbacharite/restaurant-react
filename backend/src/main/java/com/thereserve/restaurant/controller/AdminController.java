package com.thereserve.restaurant.controller;

import com.thereserve.restaurant.dto.AppDataResponse;
import com.thereserve.restaurant.dto.ReservationResponse;
import com.thereserve.restaurant.dto.ReservationReportResponse;
import com.thereserve.restaurant.dto.RestaurantClosureRequest;
import com.thereserve.restaurant.dto.RestaurantClosureResponse;
import com.thereserve.restaurant.dto.StatusUpdateRequest;
import com.thereserve.restaurant.dto.TableCreateRequest;
import com.thereserve.restaurant.dto.TableResponse;
import com.thereserve.restaurant.dto.TableUpdateRequest;
import com.thereserve.restaurant.dto.StaffAccountRequest;
import com.thereserve.restaurant.dto.StaffRestaurantAssignmentRequest;
import com.thereserve.restaurant.dto.UserResponse;
import com.thereserve.restaurant.service.ReservationService;
import com.thereserve.restaurant.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.DeleteMapping;

import java.time.LocalDate;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final ReservationService reservationService;
    private final UserService userService;

    public AdminController(ReservationService reservationService, UserService userService) {
        this.reservationService = reservationService;
        this.userService = userService;
    }

    @GetMapping("/data")
    public AppDataResponse getData() {
        return reservationService.getData();
    }

    @PutMapping("/reservations/{id}/status")
    public ReservationResponse updateStatus(@PathVariable long id, @Valid @RequestBody StatusUpdateRequest request) {
        return reservationService.updateStatus(id, request.status());
    }

    @PutMapping("/tables/{id}/status")
    public TableResponse updateTableStatus(@PathVariable long id, @Valid @RequestBody StatusUpdateRequest request) {
        return reservationService.updateTableStatus(id, request.status());
    }

    @PostMapping("/tables")
    @ResponseStatus(HttpStatus.CREATED)
    public TableResponse addTable(@Valid @RequestBody TableCreateRequest request) {
        return reservationService.addTable(request.name(), request.capacity(), request.location(),
                request.type(), request.restaurantId() == null || request.restaurantId().isBlank()
                        ? "the-reserve" : request.restaurantId().trim());
    }

    @PutMapping("/tables/{id}")
    public TableResponse updateTable(@PathVariable long id, @Valid @RequestBody TableUpdateRequest request) {
        return reservationService.updateTable(id, request.name(), request.capacity(), request.location(), request.type());
    }

    @DeleteMapping("/users/{id}")
    public Map<String, Boolean> deleteUser(@PathVariable long id) {
        userService.delete(id);
        return Map.of("success", true);
    }

    @GetMapping("/staff")
    public java.util.List<UserResponse> getStaff() {
        return userService.getStaff();
    }

    @PostMapping("/staff")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createStaff(@Valid @RequestBody StaffAccountRequest request) {
        return userService.createStaff(request);
    }

    @PutMapping("/staff/{id}/restaurant")
    public UserResponse assignStaffRestaurant(@PathVariable long id,
                                              @Valid @RequestBody StaffRestaurantAssignmentRequest request) {
        return userService.assignManagerRestaurant(id, request.restaurantId());
    }

    @GetMapping("/reports/reservations")
    public ReservationReportResponse getReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return reservationService.getReport(start, end);
    }

    @GetMapping("/reports/reservations.csv")
    public ResponseEntity<String> getReservationCsv(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reservations.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(reservationService.getReservationCsv(start, end));
    }

    @GetMapping("/closures")
    public java.util.List<RestaurantClosureResponse> getClosures() {
        return reservationService.getClosures();
    }

    @PostMapping("/closures")
    @ResponseStatus(HttpStatus.CREATED)
    public RestaurantClosureResponse createClosure(@Valid @RequestBody RestaurantClosureRequest request) {
        return reservationService.createClosure(request);
    }

    @DeleteMapping("/closures/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteClosure(@PathVariable long id) {
        reservationService.deleteClosure(id);
    }
}
