package com.thereserve.restaurant.controller;

import com.thereserve.restaurant.dto.AvailabilityDataResponse;
import com.thereserve.restaurant.dto.AvailabilityResponse;
import com.thereserve.restaurant.dto.AvailabilitySlotResponse;
import com.thereserve.restaurant.dto.DateTimeResponse;
import com.thereserve.restaurant.service.ReservationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@RestController
@RequestMapping("/api")
public class AppDataController {
    private final ReservationService reservationService;

    public AppDataController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/data")
    public AvailabilityDataResponse getData() {
        return reservationService.getAvailabilityData();
    }

    @GetMapping("/availability/slots")
    public List<AvailabilitySlotResponse> getAvailabilitySlots(
            @RequestParam(required = false) String restaurantId,
            @RequestParam LocalDate date,
            @RequestParam int partySize,
            @RequestParam(required = false, defaultValue = "any") String seatingPreference
    ) {
        return reservationService.getAvailabilitySlots(restaurantId, date, partySize, seatingPreference);
    }

    @GetMapping("/availability")
    public AvailabilityResponse getAvailability(
            @RequestParam(required = false) String restaurantId,
            @RequestParam LocalDate date,
            @RequestParam int partySize,
            @RequestParam LocalTime time
    ) {
        return reservationService.getAvailability(restaurantId, date, partySize, time);
    }

    @GetMapping("/datetime")
    public DateTimeResponse getDateTime() {
        Instant now = Instant.now();
        return new DateTimeResponse(
                now.toString(),
                ZonedDateTime.now().format(DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH)),
                LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")),
                now.toEpochMilli()
        );
    }
}
