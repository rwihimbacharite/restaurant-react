package com.thereserve.restaurant.dto;

import java.util.List;

public record AvailabilityDataResponse(
        RestaurantResponse restaurant,
        List<TableResponse> tables,
        List<ReservationAvailabilityResponse> reservations
) {
}
