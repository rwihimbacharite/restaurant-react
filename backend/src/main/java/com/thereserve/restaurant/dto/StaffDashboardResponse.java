package com.thereserve.restaurant.dto;

import java.util.List;

public record StaffDashboardResponse(
        String restaurantId,
        RestaurantResponse restaurant,
        List<TableResponse> tables,
        List<StaffReservationResponse> reservations
) {
}
