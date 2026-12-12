package com.thereserve.restaurant.controller;

import com.thereserve.restaurant.dto.ReviewCreateRequest;
import com.thereserve.restaurant.dto.ReviewResponse;
import com.thereserve.restaurant.service.CustomerFeaturesService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CustomerFeaturesController {
    private final CustomerFeaturesService featuresService;

    public CustomerFeaturesController(CustomerFeaturesService featuresService) {
        this.featuresService = featuresService;
    }

    @GetMapping("/api/restaurants/{restaurantId}/reviews")
    public List<ReviewResponse> getReviews(@PathVariable String restaurantId) {
        return featuresService.getReviews(restaurantId);
    }

    @PostMapping("/api/account/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse createReview(@Valid @RequestBody ReviewCreateRequest request, Authentication authentication) {
        return featuresService.createReview(request, authentication.getName());
    }
}
