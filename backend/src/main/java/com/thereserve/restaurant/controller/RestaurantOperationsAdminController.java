package com.thereserve.restaurant.controller;

import com.thereserve.restaurant.dto.ReviewModerationRequest;
import com.thereserve.restaurant.dto.ReviewResponse;
import com.thereserve.restaurant.service.CustomerFeaturesService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/admin")
public class RestaurantOperationsAdminController {
    private final CustomerFeaturesService featuresService;

    public RestaurantOperationsAdminController(CustomerFeaturesService featuresService) {
        this.featuresService = featuresService;
    }

    @PutMapping("/reviews/{id}")
    public ReviewResponse moderateReview(@PathVariable long id, @Valid @RequestBody ReviewModerationRequest request) {
        return featuresService.moderateReview(id, request);
    }
}
