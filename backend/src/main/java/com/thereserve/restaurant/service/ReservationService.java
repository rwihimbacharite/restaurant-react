package com.thereserve.restaurant.service;

import com.thereserve.restaurant.dto.AppDataResponse;
import com.thereserve.restaurant.dto.AvailabilityDataResponse;
import com.thereserve.restaurant.dto.PreorderItemRequest;
import com.thereserve.restaurant.dto.ReservationAvailabilityResponse;
import com.thereserve.restaurant.dto.ReservationCreateRequest;
import com.thereserve.restaurant.dto.ReservationResponse;
import com.thereserve.restaurant.dto.ReservationUpdateRequest;
import com.thereserve.restaurant.dto.RestaurantResponse;
import com.thereserve.restaurant.dto.TableResponse;
import com.thereserve.restaurant.dto.UserResponse;
import com.thereserve.restaurant.model.AppUser;
import com.thereserve.restaurant.model.DiningTable;
import com.thereserve.restaurant.model.PreorderItem;
import com.thereserve.restaurant.model.Reservation;
import com.thereserve.restaurant.repository.AppUserRepository;
import com.thereserve.restaurant.repository.DiningTableRepository;
import com.thereserve.restaurant.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ReservationService {
    private static final Map<String, String> RESTAURANTS = Map.of(
            "the-reserve", "The Reserve",
            "ember-oak", "Ember & Oak",
            "saffron-garden", "Saffron Garden",
            "la-maison", "La Maison",
            "sakura-table", "Sakura Table",
            "coastal-catch", "Coastal Catch"
    );
    private static final Set<String> ACTIVE_STATUSES = Set.of("pending", "approved", "seated");
    private static final Set<String> VALID_STATUSES = Set.of(
            "pending", "approved", "seated", "completed", "cancelled", "rejected"
    );
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final DiningTableRepository tableRepository;
    private final ReservationRepository reservationRepository;
    private final AppUserRepository userRepository;
    private final String restaurantName;
    private final LocalTime openTime;
    private final LocalTime closeTime;
    private final int slotInterval;

    public ReservationService(
            DiningTableRepository tableRepository,
            ReservationRepository reservationRepository,
            AppUserRepository userRepository,
            @Value("${app.restaurant.name}") String restaurantName,
            @Value("${app.restaurant.open-time}") LocalTime openTime,
            @Value("${app.restaurant.close-time}") LocalTime closeTime,
            @Value("${app.restaurant.slot-interval}") int slotInterval
    ) {
        this.tableRepository = tableRepository;
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
        this.restaurantName = restaurantName;
        this.openTime = openTime;
        this.closeTime = closeTime;
        this.slotInterval = slotInterval;
    }

    @Transactional(readOnly = true)
    public AppDataResponse getData() {
        return new AppDataResponse(
                new RestaurantResponse(restaurantName, openTime.format(TIME_FORMAT), closeTime.format(TIME_FORMAT), slotInterval),
                tableRepository.findAllByOrderByIdAsc().stream().map(this::toTableResponse).toList(),
                reservationRepository.findAllByOrderByDateAscTimeAsc().stream().map(this::toResponse).toList(),
                userRepository.findAllByOrderByCreatedAtDesc().stream()
                        .filter(user -> user.getRole().equals("user"))
                        .map(this::toUserResponse)
                        .toList()
        );
    }

    @Transactional(readOnly = true)
    public AvailabilityDataResponse getAvailabilityData() {
        return new AvailabilityDataResponse(
                new RestaurantResponse(restaurantName, openTime.format(TIME_FORMAT), closeTime.format(TIME_FORMAT), slotInterval),
                tableRepository.findAllByOrderByIdAsc().stream().map(this::toTableResponse).toList(),
                reservationRepository.findAllByOrderByDateAscTimeAsc().stream()
                        .map(reservation -> new ReservationAvailabilityResponse(
                                reservation.getDate().toString(),
                                reservation.getTime().format(TIME_FORMAT),
                                reservation.getRestaurantId(),
                                reservation.getTable().getId(),
                                reservation.getStatus()
                        ))
                        .toList()
        );
    }

    @Transactional
    public ReservationResponse create(ReservationCreateRequest request) {
        return create(request, null);
    }

    @Transactional
    public ReservationResponse create(ReservationCreateRequest request, String userEmail) {
        String restaurantId = request.restaurantId() == null || request.restaurantId().isBlank()
                ? "the-reserve"
                : request.restaurantId().trim();
        String selectedRestaurant = RESTAURANTS.get(restaurantId);
        if (selectedRestaurant == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a valid restaurant");
        }
        List<PreorderItemRequest> preorder = request.preorder() == null ? List.of() : request.preorder();
        if (preorder.size() > 100) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "A preorder can contain at most 100 items");
        }
        validateTime(request.time());
        DiningTable table = findAvailableTable(restaurantId, request.date(), request.time(), request.partySize(), null);
        Reservation reservation = new Reservation();
        reservation.setName(request.name().trim());
        reservation.setContact(request.contact().trim());
        reservation.setPartySize(request.partySize());
        reservation.setDate(request.date());
        reservation.setTime(request.time());
        reservation.setRestaurantId(restaurantId);
        reservation.setRestaurantName(selectedRestaurant);
        reservation.setPreorder(preorder.stream()
                .map(item -> new PreorderItem(item.name().trim(), item.quantity()))
                .toList());
        reservation.setSpecialRequests(request.specialRequests() == null ? "" : request.specialRequests().trim());
        reservation.setTable(table);
        if (userEmail != null && !userEmail.isBlank()) {
            reservation.setUser(userRepository.findByEmailIgnoreCase(userEmail)
                    .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Account no longer exists")));
        }
        reservation.setStatus("pending");
        reservation.setCreatedAt(java.time.Instant.now());
        return toResponse(reservationRepository.save(reservation));
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getUserReservations(String userEmail) {
        AppUser user = userRepository.findByEmailIgnoreCase(userEmail)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        return reservationRepository.findByUser_IdOrderByDateDescTimeDesc(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReservationResponse getById(long id) {
        return toResponse(findReservation(id));
    }

    @Transactional
    public ReservationResponse update(long id, ReservationUpdateRequest request) {
        Reservation reservation = findReservation(id);
        if (Set.of("seated", "cancelled").contains(reservation.getStatus())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot modify this reservation");
        }
        validateTime(request.time());
        DiningTable table = findAvailableTable(
                reservation.getRestaurantId(),
                request.date(),
                request.time(),
                request.partySize(),
                reservation.getId()
        );
        reservation.setName(request.name().trim());
        reservation.setContact(request.contact().trim());
        reservation.setPartySize(request.partySize());
        reservation.setDate(request.date());
        reservation.setTime(request.time());
        reservation.setSpecialRequests(request.specialRequests() == null ? "" : request.specialRequests().trim());
        reservation.setTable(table);
        reservation.setStatus("pending");
        return toResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse cancel(long id) {
        Reservation reservation = findReservation(id);
        if (reservation.getStatus().equals("seated")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot cancel a seated reservation");
        }
        reservation.setStatus("cancelled");
        reservation.getTable().setOccupied(false);
        return toResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse updateStatus(long id, String status) {
        if (!VALID_STATUSES.contains(status)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a valid reservation status");
        }
        Reservation reservation = findReservation(id);
        reservation.setStatus(status);
        if (status.equals("seated")) {
            reservation.getTable().setOccupied(true);
        } else if (Set.of("completed", "cancelled", "rejected").contains(status)) {
            reservation.getTable().setOccupied(false);
        }
        return toResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public TableResponse addTable(String name, int capacity) {
        String normalizedName = name.trim();
        if (tableRepository.findByNameIgnoreCase(normalizedName).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "A table with that name already exists");
        }
        return toTableResponse(tableRepository.save(new DiningTable(normalizedName, capacity)));
    }

    @Transactional
    public TableResponse updateTable(long id, String name, int capacity) {
        DiningTable table = tableRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Table not found"));
        String normalizedName = name.trim();
        tableRepository.findByNameIgnoreCase(normalizedName)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ApiException(HttpStatus.CONFLICT, "A table with that name already exists");
                });
        table.setName(normalizedName);
        table.setCapacity(capacity);
        return toTableResponse(tableRepository.save(table));
    }

    private DiningTable findAvailableTable(
            String restaurantId,
            LocalDate date,
            LocalTime time,
            int partySize,
            Long excludeReservationId
    ) {
        int start = time.getHour() * 60 + time.getMinute();
        int end = start + slotInterval;
        List<Reservation> reservationsForDate = reservationRepository.findByDate(date);
        return tableRepository.findAllByOrderByIdAsc().stream()
                .filter(table -> table.getCapacity() >= partySize)
                .filter(table -> reservationsForDate.stream().noneMatch(reservation ->
                        (excludeReservationId == null || !reservation.getId().equals(excludeReservationId))
                                && reservation.getTable().getId().equals(table.getId())
                                && reservation.getRestaurantId().equals(restaurantId)
                                && ACTIVE_STATUSES.contains(reservation.getStatus())
                                && start < minutes(reservation.getTime()) + slotInterval
                                && end > minutes(reservation.getTime())
                ))
                .findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.CONFLICT, "No available tables for that time and party size"));
    }

    private void validateTime(LocalTime time) {
        if (time.getSecond() != 0 || time.getNano() != 0
                || time.isBefore(openTime)
                || !time.isBefore(closeTime.minusMinutes(slotInterval))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Time outside restaurant hours");
        }
        int difference = minutes(time) - minutes(openTime);
        if (difference % slotInterval != 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid time slot");
        }
    }

    private int minutes(LocalTime time) {
        return time.getHour() * 60 + time.getMinute();
    }

    private Reservation findReservation(long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Not found"));
    }

    private ReservationResponse toResponse(Reservation reservation) {
        return new ReservationResponse(
                String.valueOf(reservation.getId()),
                reservation.getName(),
                reservation.getContact(),
                reservation.getPartySize(),
                reservation.getDate().toString(),
                reservation.getTime().format(TIME_FORMAT),
                reservation.getRestaurantId(),
                reservation.getRestaurantName(),
                reservation.getPreorder().stream()
                        .map(item -> new PreorderItemRequest(item.getName(), item.getQuantity()))
                        .toList(),
                reservation.getSpecialRequests(),
                reservation.getTable().getId(),
                reservation.getTable().getName(),
                reservation.getStatus(),
                reservation.getCreatedAt()
        );
    }

    private TableResponse toTableResponse(DiningTable table) {
        return new TableResponse(table.getId(), table.getName(), table.getCapacity(), table.isOccupied());
    }

    private UserResponse toUserResponse(AppUser user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getPhone(), user.getRole(), user.getCreatedAt());
    }
}
