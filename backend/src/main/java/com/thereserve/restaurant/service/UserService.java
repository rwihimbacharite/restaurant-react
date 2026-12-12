package com.thereserve.restaurant.service;

import com.thereserve.restaurant.dto.LoginRequest;
import com.thereserve.restaurant.dto.AccountProfileResponse;
import com.thereserve.restaurant.dto.ProfileUpdateRequest;
import com.thereserve.restaurant.dto.UserRegistrationRequest;
import com.thereserve.restaurant.dto.UserResponse;
import com.thereserve.restaurant.dto.StaffAccountRequest;
import com.thereserve.restaurant.model.AppUser;
import com.thereserve.restaurant.model.Reservation;
import com.thereserve.restaurant.repository.AppUserRepository;
import com.thereserve.restaurant.repository.ReservationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.LinkedHashSet;
import java.util.Locale;

@Service
public class UserService {
    private static final Set<String> RESTAURANT_IDS = Set.of(
            "the-reserve", "ember-oak", "saffron-garden", "la-maison", "sakura-table", "coastal-catch");
    private final AppUserRepository userRepository;
    private final ReservationRepository reservationRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            AppUserRepository userRepository,
            ReservationRepository reservationRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.reservationRepository = reservationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(UserRegistrationRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Email already registered");
        }
        AppUser user = new AppUser(
                request.name().trim(),
                email,
                request.phone() == null ? "" : request.phone().trim(),
                passwordEncoder.encode(request.password()),
                "user",
                Instant.now()
        );
        return toResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public UserResponse login(LoginRequest request) {
        AppUser user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .filter(existing -> passwordEncoder.matches(request.password(), existing.getPasswordHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse findByEmail(String email) {
        return toResponse(requireUser(email));
    }

    @Transactional(readOnly = true)
    public java.util.List<UserResponse> getStaff() {
        return userRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(user -> Set.of("host", "manager").contains(user.getRole()))
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public UserResponse createStaff(StaffAccountRequest request) {
        String role = request.role().trim().toLowerCase(Locale.ROOT);
        if (!Set.of("host", "manager").contains(role)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Staff role must be host or manager");
        }
        String restaurantId = request.restaurantId() == null || request.restaurantId().isBlank()
                ? null : request.restaurantId().trim();
        if (role.equals("manager") && !RESTAURANT_IDS.contains(restaurantId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Assign each manager to a valid restaurant");
        }
        if (role.equals("host") && restaurantId != null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Restaurant assignments are for managers only");
        }
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Email already registered");
        }
        if (request.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Password must be at most 72 UTF-8 bytes");
        }
        AppUser staff = new AppUser(request.name().trim(), email,
                request.phone() == null ? "" : request.phone().trim(),
                passwordEncoder.encode(request.password()), role, Instant.now());
        staff.setRestaurantId(restaurantId);
        return toResponse(userRepository.save(staff));
    }

    @Transactional(readOnly = true)
    public String getManagerRestaurantId(String email) {
        AppUser manager = requireUser(email);
        if (!manager.getRole().equals("manager")) {
            return null;
        }
        if (!RESTAURANT_IDS.contains(manager.getRestaurantId())) {
            throw new ApiException(HttpStatus.CONFLICT, "This manager account must be assigned to a restaurant");
        }
        return manager.getRestaurantId();
    }

    @Transactional
    public UserResponse assignManagerRestaurant(long id, String restaurantId) {
        AppUser manager = userRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Staff account not found"));
        if (!manager.getRole().equals("manager")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only manager accounts can be assigned to a restaurant");
        }
        String normalizedRestaurantId = restaurantId == null ? "" : restaurantId.trim();
        if (!RESTAURANT_IDS.contains(normalizedRestaurantId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a valid restaurant");
        }
        manager.setRestaurantId(normalizedRestaurantId);
        return toResponse(manager);
    }

    @Transactional(readOnly = true)
    public AccountProfileResponse getProfile(String email) {
        AppUser user = requireUser(email);
        return new AccountProfileResponse(
                toResponse(user),
                user.getDietaryPreferences(),
                user.getAllergies(),
                Set.copyOf(user.getFavoriteRestaurantIds())
        );
    }

    @Transactional
    public AccountProfileResponse updateProfile(String email, ProfileUpdateRequest request) {
        AppUser user = requireUser(email);
        user.setName(request.name().trim());
        user.setPhone(request.phone() == null ? "" : request.phone().trim());
        user.setDietaryPreferences(request.dietaryPreferences() == null ? "" : request.dietaryPreferences().trim());
        user.setAllergies(request.allergies() == null ? "" : request.allergies().trim());
        return getProfile(email);
    }

    @Transactional
    public AccountProfileResponse updateFavorites(String email, Set<String> restaurantIds) {
        Set<String> validRestaurantIds = Set.of(
                "the-reserve", "ember-oak", "saffron-garden", "la-maison", "sakura-table", "coastal-catch"
        );
        if (restaurantIds == null || restaurantIds.size() > validRestaurantIds.size()
                || !validRestaurantIds.containsAll(restaurantIds)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose valid restaurants to save as favorites");
        }
        AppUser user = requireUser(email);
        user.setFavoriteRestaurantIds(new LinkedHashSet<>(restaurantIds));
        return getProfile(email);
    }

    @Transactional
    public void changePassword(String email, String currentPassword, String newPassword) {
        AppUser user = requireUser(email);
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Current password is incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
    }

    @Transactional
    public void deleteCurrentUser(String email, String currentPassword) {
        AppUser user = requireUser(email);
        if (user.getRole().equals("admin")) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Administrator accounts cannot be deleted here");
        }
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Current password is incorrect");
        }
        anonymizeReservations(user);
        userRepository.delete(user);
    }

    @Transactional
    public void delete(long id) {
        AppUser user = userRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        if (user.getRole().equals("admin")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "The administrator account cannot be deleted");
        }
        anonymizeReservations(user);
        userRepository.delete(user);
    }

    private void anonymizeReservations(AppUser user) {
        for (Reservation reservation : reservationRepository.findByUser_IdOrderByDateDescTimeDesc(user.getId())) {
            reservation.setName("Deleted account");
            reservation.setContact("");
            reservation.setUser(null);
            if (Set.of("pending", "approved").contains(reservation.getStatus())
                    && !reservation.getDate().isBefore(LocalDate.now())) {
                reservation.setStatus("cancelled");
            }
        }
    }

    private AppUser requireUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private UserResponse toResponse(AppUser user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getPhone(),
                user.getRole(), user.getCreatedAt(), user.getRestaurantId());
    }
}
