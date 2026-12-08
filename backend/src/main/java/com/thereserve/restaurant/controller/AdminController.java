package com.thereserve.restaurant.controller;

import com.thereserve.restaurant.dto.AppDataResponse;
import com.thereserve.restaurant.dto.ReservationResponse;
import com.thereserve.restaurant.dto.StatusUpdateRequest;
import com.thereserve.restaurant.dto.TableCreateRequest;
import com.thereserve.restaurant.dto.TableResponse;
import com.thereserve.restaurant.dto.TableUpdateRequest;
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

    @PostMapping("/tables")
    @ResponseStatus(HttpStatus.CREATED)
    public TableResponse addTable(@Valid @RequestBody TableCreateRequest request) {
        return reservationService.addTable(request.name(), request.capacity());
    }

    @PutMapping("/tables/{id}")
    public TableResponse updateTable(@PathVariable long id, @Valid @RequestBody TableUpdateRequest request) {
        return reservationService.updateTable(id, request.name(), request.capacity());
    }

    @DeleteMapping("/users/{id}")
    public Map<String, Boolean> deleteUser(@PathVariable long id) {
        userService.delete(id);
        return Map.of("success", true);
    }
}
