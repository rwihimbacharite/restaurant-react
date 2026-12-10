package com.thereserve.restaurant.service;

import com.thereserve.restaurant.dto.ReviewCreateRequest;
import com.thereserve.restaurant.dto.ReviewModerationRequest;
import com.thereserve.restaurant.dto.ReviewResponse;
import com.thereserve.restaurant.dto.WaitlistCreateRequest;
import com.thereserve.restaurant.dto.WaitlistEntryResponse;
import com.thereserve.restaurant.model.AppUser;
import com.thereserve.restaurant.model.RestaurantReview;
import com.thereserve.restaurant.model.WaitlistEntry;
import com.thereserve.restaurant.repository.AppUserRepository;
import com.thereserve.restaurant.repository.RestaurantReviewRepository;
import com.thereserve.restaurant.repository.WaitlistEntryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@Service
public class CustomerFeaturesService {
    private static final Set<String> RESTAURANT_IDS = Set.of(
            "the-reserve", "ember-oak", "saffron-garden", "la-maison", "sakura-table", "coastal-catch");
    private final WaitlistEntryRepository waitlistRepository;
    private final RestaurantReviewRepository reviewRepository;
    private final AppUserRepository userRepository;

    public CustomerFeaturesService(WaitlistEntryRepository waitlistRepository,
                                  RestaurantReviewRepository reviewRepository,
                                  AppUserRepository userRepository) {
        this.waitlistRepository = waitlistRepository;
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public WaitlistEntryResponse joinWaitlist(WaitlistCreateRequest request) {
        String restaurantId = request.restaurantId() == null || request.restaurantId().isBlank()
                ? "the-reserve" : request.restaurantId().trim();
        if (!RESTAURANT_IDS.contains(restaurantId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a valid restaurant");
        }
        WaitlistEntry entry = waitlistRepository.save(new WaitlistEntry(request.name().trim(),
                request.contact().trim(), restaurantId, request.date(), request.time(), request.partySize()));
        return toResponse(entry);
    }

    @Transactional(readOnly = true)
    public WaitlistEntryResponse getWaitlistEntry(long id, String confirmationCode) {
        WaitlistEntry entry = waitlistRepository.findByIdAndConfirmationCode(id, confirmationCode)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "A valid waitlist confirmation code is required"));
        return toResponse(entry);
    }

    @Transactional(readOnly = true)
    public List<WaitlistEntryResponse> getWaitlist() {
        return waitlistRepository.findAllByOrderByCreatedAtAsc().stream().map(this::toResponse).toList();
    }

    @Transactional
    public WaitlistEntryResponse updateWaitlistStatus(long id, String status) {
        if (!Set.of("queued", "offered", "accepted", "expired", "cancelled").contains(status)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a valid waitlist status");
        }
        WaitlistEntry entry = waitlistRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Waitlist entry not found"));
        if (entry.getStatus().equals("offered") && entry.getOfferExpiresAt() != null
                && entry.getOfferExpiresAt().isBefore(Instant.now()) && status.equals("accepted")) {
            entry.setStatus("expired");
            throw new ApiException(HttpStatus.CONFLICT, "The waitlist offer has expired");
        }
        entry.setStatus(status);
        entry.setOfferExpiresAt(status.equals("offered") ? Instant.now().plusSeconds(600) : null);
        return toResponse(waitlistRepository.save(entry));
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

    private WaitlistEntryResponse toResponse(WaitlistEntry entry) {
        return new WaitlistEntryResponse(entry.getId(), entry.getName(), entry.getContact(),
                entry.getRestaurantId(), entry.getDate(), entry.getTime(), entry.getPartySize(),
                entry.getStatus(), entry.getConfirmationCode(), entry.getOfferExpiresAt(), entry.getCreatedAt());
    }

    private ReviewResponse toResponse(RestaurantReview review) {
        return new ReviewResponse(review.getId(), review.getRestaurantId(), review.getUser().getName(),
                review.getRating(), review.getComment(), review.getStatus(), review.getRestaurantResponse(),
                review.getCreatedAt());
    }
}
