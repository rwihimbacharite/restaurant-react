package com.thereserve.restaurant.dto;

public record TableResponse(Long id, String name, int capacity, boolean occupied,
                            String location, String type, String operationalStatus, String restaurantId) {
}
