package com.thereserve.restaurant.dto;

import java.util.List;

public record AppDataResponse(
        RestaurantResponse restaurant,
        List<TableResponse> tables,
        List<ReservationResponse> reservations,
        List<UserResponse> users
) {
}
