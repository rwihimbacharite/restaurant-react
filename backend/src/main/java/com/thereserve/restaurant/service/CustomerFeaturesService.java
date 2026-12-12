package com.thereserve.restaurant.service;

import com.thereserve.restaurant.dto.ReviewCreateRequest;
import com.thereserve.restaurant.dto.ReviewModerationRequest;
import com.thereserve.restaurant.dto.ReviewResponse;
import com.thereserve.restaurant.model.AppUser;
import com.thereserve.restaurant.model.RestaurantReview;
import com.thereserve.restaurant.repository.AppUserRepository;
import com.thereserve.restaurant.repository.RestaurantReviewRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class CustomerFeaturesService {
    private static final Set<String> RESTAURANT_IDS = Set.of(
            "the-reserve", "ember-oak", "saffron-garden", "la-maison", "sakura-table", "coastal-catch");
    private final RestaurantReviewRepository reviewRepository;
    private final AppUserRepository userRepository;

    public CustomerFeaturesService(RestaurantReviewRepository reviewRepository,
                                  AppUserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ReviewResponse createReview(ReviewCreateRequest request, String email) {
        String restaurantId = request.restaurantId().trim();
        if (!RESTAURANT_IDS.contains(restaurantId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a valid restaurant");
        }
        AppUser user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Account no longer exists"));
        return toResponse(reviewRepository.save(new RestaurantReview(restaurantId, user,
                request.rating(), request.comment().trim())));
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviews(String restaurantId) {
        if (!RESTAURANT_IDS.contains(restaurantId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a valid restaurant");
        }
        return reviewRepository.findByRestaurantIdAndStatusOrderByCreatedAtDesc(restaurantId, "published")
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public ReviewResponse moderateReview(long id, ReviewModerationRequest request) {
        if (!Set.of("published", "hidden").contains(request.status())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a valid review status");
        }
        RestaurantReview review = reviewRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Review not found"));
        review.setStatus(request.status());
        review.setRestaurantResponse(request.response() == null ? null : request.response().trim());
        return toResponse(reviewRepository.save(review));
    }

    private ReviewResponse toResponse(RestaurantReview review) {
        return new ReviewResponse(review.getId(), review.getRestaurantId(), review.getUser().getName(),
                review.getRating(), review.getComment(), review.getStatus(), review.getRestaurantResponse(),
                review.getCreatedAt());
    }
}
