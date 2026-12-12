package com.thereserve.restaurant.service;

import com.thereserve.restaurant.dto.AppDataResponse;
import com.thereserve.restaurant.dto.AvailabilityResponse;
import com.thereserve.restaurant.dto.AvailabilityDataResponse;
import com.thereserve.restaurant.dto.AvailabilitySlotResponse;
import com.thereserve.restaurant.dto.PreorderItemRequest;
import com.thereserve.restaurant.dto.ReservationHoldRequest;
import com.thereserve.restaurant.dto.ReservationHoldResponse;
import com.thereserve.restaurant.dto.ReservationAvailabilityResponse;
import com.thereserve.restaurant.dto.ReservationCreateRequest;
import com.thereserve.restaurant.dto.ReservationResponse;
import com.thereserve.restaurant.dto.ReservationReportResponse;
import com.thereserve.restaurant.dto.StaffDashboardResponse;
import com.thereserve.restaurant.dto.StaffReservationResponse;
import com.thereserve.restaurant.dto.RestaurantClosureRequest;
import com.thereserve.restaurant.dto.RestaurantClosureResponse;
import com.thereserve.restaurant.dto.ReservationUpdateRequest;
import com.thereserve.restaurant.dto.RestaurantResponse;
import com.thereserve.restaurant.dto.TableResponse;
import com.thereserve.restaurant.dto.UserResponse;
import com.thereserve.restaurant.model.AppUser;
import com.thereserve.restaurant.model.DiningTable;
import com.thereserve.restaurant.model.PreorderItem;
import com.thereserve.restaurant.model.Reservation;
import com.thereserve.restaurant.model.ReservationHold;
import com.thereserve.restaurant.model.RestaurantClosure;
import com.thereserve.restaurant.repository.AppUserRepository;
import com.thereserve.restaurant.repository.DiningTableRepository;
import com.thereserve.restaurant.repository.ReservationRepository;
import com.thereserve.restaurant.repository.ReservationHoldRepository;
import com.thereserve.restaurant.repository.RestaurantClosureRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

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
    private static final Set<String> ACTIVE_STATUSES = Set.of("pending", "approved", "arrived", "seated");
    private static final Set<String> VALID_STATUSES = Set.of(
            "pending", "approved", "arrived", "seated", "completed", "cancelled", "rejected", "no_show"
    );
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final DiningTableRepository tableRepository;
    private final ReservationRepository reservationRepository;
    private final AppUserRepository userRepository;
    private final ReservationHoldRepository holdRepository;
    private final RestaurantClosureRepository closureRepository;
    private final String restaurantName;
    private final LocalTime openTime;
    private final LocalTime closeTime;
    private final int slotInterval;
    private final int diningDurationMinutes;
    private final int shortPartyDurationMinutes;
    private final int largePartyDurationMinutes;
    private final int reservationHoldMinutes;
    private final int cancellationDeadlineHours;
    private final int minimumLeadMinutes;
    private final int bookingWindowDays;
    private final ZoneId restaurantTimeZone;

    public ReservationService(
            DiningTableRepository tableRepository,
            ReservationRepository reservationRepository,
            AppUserRepository userRepository,
            ReservationHoldRepository holdRepository,
            RestaurantClosureRepository closureRepository,
            @Value("${app.restaurant.name}") String restaurantName,
            @Value("${app.restaurant.open-time}") LocalTime openTime,
            @Value("${app.restaurant.close-time}") LocalTime closeTime,
            @Value("${app.restaurant.slot-interval}") int slotInterval,
            @Value("${app.restaurant.dining-duration-minutes:120}") int diningDurationMinutes,
            @Value("${app.restaurant.duration.small-party-minutes:90}") int shortPartyDurationMinutes,
            @Value("${app.restaurant.duration.large-party-minutes:150}") int largePartyDurationMinutes,
            @Value("${app.booking.hold-minutes:5}") int reservationHoldMinutes,
            @Value("${app.booking.cancellation-deadline-hours:2}") int cancellationDeadlineHours,
            @Value("${app.booking.min-lead-minutes:60}") int minimumLeadMinutes,
            @Value("${app.booking.window-days:60}") int bookingWindowDays,
            @Value("${app.restaurant.time-zone:Africa/Kigali}") String restaurantTimeZone
    ) {
        this.tableRepository = tableRepository;
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
        this.holdRepository = holdRepository;
        this.closureRepository = closureRepository;
        this.restaurantName = restaurantName;
        this.openTime = openTime;
        this.closeTime = closeTime;
        this.slotInterval = slotInterval;
        this.diningDurationMinutes = diningDurationMinutes;
        this.shortPartyDurationMinutes = shortPartyDurationMinutes;
        this.largePartyDurationMinutes = largePartyDurationMinutes;
        this.reservationHoldMinutes = reservationHoldMinutes;
        this.cancellationDeadlineHours = cancellationDeadlineHours;
        this.minimumLeadMinutes = minimumLeadMinutes;
        this.bookingWindowDays = bookingWindowDays;
        this.restaurantTimeZone = ZoneId.of(restaurantTimeZone);
    }

    @Transactional(readOnly = true)
    public AppDataResponse getData() {
        return new AppDataResponse(
                restaurantResponse(),
                tableRepository.findAllByOrderByIdAsc().stream().map(this::toTableResponse).toList(),
                reservationRepository.findAllByOrderByDateAscTimeAsc().stream().map(this::toResponse).toList(),
                userRepository.findAllByOrderByCreatedAtDesc().stream()
                        .filter(user -> user.getRole().equals("user"))
                        .map(this::toUserResponse)
                        .toList()
        );
    }

    @Transactional(readOnly = true)
    public StaffDashboardResponse getStaffDashboard(String restaurantId) {
        List<Reservation> reservations = reservationRepository.findAllByOrderByDateAscTimeAsc().stream()
                .filter(reservation -> restaurantId == null || reservation.getRestaurantId().equals(restaurantId))
                .toList();
        List<DiningTable> tables = (restaurantId == null
                ? tableRepository.findAllByOrderByIdAsc()
                : tableRepository.findByRestaurantIdOrderByIdAsc(restaurantId));
        return new StaffDashboardResponse(
                restaurantId,
                restaurantResponse(),
                tables.stream().map(this::toTableResponse).toList(),
                reservations.stream()
                        .map(reservation -> new StaffReservationResponse(
                                String.valueOf(reservation.getId()),
                                reservation.getName(),
                                reservation.getContact(),
                                reservation.getPartySize(),
                                reservation.getDate().toString(),
                                reservation.getTime().format(TIME_FORMAT),
                                reservation.getRestaurantName(),
                                reservation.getSpecialRequests(),
                                reservation.getTable().getId(),
                                reservation.getTable().getName(),
                                reservation.getStatus(),
                                reservation.getSeatingPreference(),
                                reservation.getBookingSource(),
                                reservation.getDurationMinutes()
                        ))
                        .toList()
        );
    }

    @Transactional(readOnly = true)
    public AvailabilityDataResponse getAvailabilityData() {
        List<ReservationAvailabilityResponse> occupancy = new ArrayList<>(
                reservationRepository.findAllByOrderByDateAscTimeAsc().stream()
                        .map(reservation -> new ReservationAvailabilityResponse(
                                reservation.getDate().toString(),
                                reservation.getTime().format(TIME_FORMAT),
                                reservation.getRestaurantId(),
                                reservation.getTable().getId(),
                                reservation.getStatus(),
                                reservation.getDurationMinutes()
                        ))
                        .toList());
        Instant now = Instant.now();
        holdRepository.findAll().stream()
                .filter(hold -> hold.getStatus().equals("active") && hold.getExpiresAt().isAfter(now))
                .map(hold -> new ReservationAvailabilityResponse(
                        hold.getDate().toString(),
                        hold.getTime().format(TIME_FORMAT),
                        hold.getRestaurantId(),
                        hold.getTable().getId(),
                        "held",
                        durationForParty(hold.getPartySize())
                ))
                .forEach(occupancy::add);
        return new AvailabilityDataResponse(
                restaurantResponse(),
                tableRepository.findAllByOrderByIdAsc().stream().map(this::toTableResponse).toList(),
                occupancy
        );
    }

    @Transactional
    public ReservationResponse create(ReservationCreateRequest request) {
        return create(request, null);
    }

    @Transactional
    public ReservationResponse create(ReservationCreateRequest request, String userEmail) {
        return create(request, userEmail, "online");
    }

    @Transactional
    public ReservationResponse create(ReservationCreateRequest request, String userEmail, String source) {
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
        validateTime(request.time(), request.partySize());
        validateBookingWindow(request.date(), request.time());
        validateOpen(restaurantId, request.date(), request.time(), request.partySize());
        ReservationHold hold = null;
        if (request.holdToken() != null && !request.holdToken().isBlank()) {
            hold = holdRepository.findByTokenAndStatus(request.holdToken(), "active")
                    .filter(candidate -> candidate.getExpiresAt().isAfter(java.time.Instant.now()))
                    .filter(candidate -> candidate.getRestaurantId().equals(restaurantId)
                            && candidate.getDate().equals(request.date())
                            && candidate.getTime().equals(request.time())
                            && candidate.getPartySize() == request.partySize())
                    .orElseThrow(() -> new ApiException(HttpStatus.CONFLICT, "Reservation hold expired or does not match"));
        }
        String seatingPreference = normalizeSeatingPreference(request.seatingPreference());
        DiningTable table = hold == null
                ? findAvailableTable(restaurantId, request.date(), request.time(), request.partySize(), null, null, seatingPreference)
                : hold.getTable();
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
        reservation.setSeatingPreference(seatingPreference);
        reservation.setBookingSource(source);
        reservation.setDurationMinutes(durationForParty(request.partySize()));
        reservation.setTable(table);
        if (userEmail != null && !userEmail.isBlank()) {
            reservation.setUser(userRepository.findByEmailIgnoreCase(userEmail)
                    .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Account no longer exists")));
        }
        reservation.setStatus("pending");
        reservation.setCreatedAt(java.time.Instant.now());
        Reservation saved = reservationRepository.save(reservation);
        if (hold != null) {
            hold.setStatus("confirmed");
        }
        return toResponse(saved);
    }

    @Transactional
    public ReservationHoldResponse createHold(ReservationHoldRequest request) {
        String restaurantId = request.restaurantId() == null || request.restaurantId().isBlank()
                ? "the-reserve" : request.restaurantId().trim();
        if (!RESTAURANTS.containsKey(restaurantId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a valid restaurant");
        }
        String preference = normalizeSeatingPreference(request.seatingPreference());
        validateTime(request.time(), request.partySize());
        validateBookingWindow(request.date(), request.time());
        validateOpen(restaurantId, request.date(), request.time(), request.partySize());
        DiningTable table = findAvailableTable(restaurantId, request.date(), request.time(),
                request.partySize(), null, null, preference);
        java.time.Instant expiresAt = java.time.Instant.now().plusSeconds(reservationHoldMinutes * 60L);
        String token = UUID.randomUUID().toString().replace("-", "");
        holdRepository.save(new ReservationHold(token, restaurantId, request.date(), request.time(),
                request.partySize(), table, expiresAt));
        return new ReservationHoldResponse(token, expiresAt, table.getName());
    }

    @Transactional
    public void releaseHold(String token) {
        ReservationHold hold = holdRepository.findByTokenAndStatus(token, "active")
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Active reservation hold not found"));
        hold.setStatus("released");
    }

    @Transactional(readOnly = true)
    public AvailabilityResponse getAvailability(String restaurantId, LocalDate date, int partySize, LocalTime requestedTime) {
        if (date == null || requestedTime == null || partySize < 1 || partySize > 20) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Date, time, and party size are required");
        }
        String selectedRestaurant = restaurantId == null || restaurantId.isBlank() ? "the-reserve" : restaurantId;
        if (!RESTAURANTS.containsKey(selectedRestaurant)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a valid restaurant");
        }
        boolean available = !isClosed(selectedRestaurant, date, requestedTime, partySize)
                && hasAvailableTable(selectedRestaurant, date, requestedTime, partySize, "any");
        List<LocalTime> alternatives = new java.util.ArrayList<>();
        for (LocalTime slot = openTime; !slot.isAfter(closeTime.minusMinutes(durationForParty(partySize)));
             slot = slot.plusMinutes(slotInterval)) {
            if (!slot.equals(requestedTime) && !isClosed(selectedRestaurant, date, slot, partySize)
                    && hasAvailableTable(selectedRestaurant, date, slot, partySize, "any")) {
                alternatives.add(slot);
                if (alternatives.size() == 3) break;
            }
        }
        return new AvailabilityResponse(selectedRestaurant, date, partySize, requestedTime, available, alternatives);
    }

    @Transactional(readOnly = true)
    public List<AvailabilitySlotResponse> getAvailabilitySlots(
            String restaurantId,
            LocalDate date,
            int partySize,
            String seatingPreference
    ) {
        if (date == null || partySize < 1 || partySize > 20) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Date and a valid party size are required");
        }
        String selectedRestaurant = restaurantId == null || restaurantId.isBlank()
                ? "the-reserve" : restaurantId.trim();
        if (!RESTAURANTS.containsKey(selectedRestaurant)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a valid restaurant");
        }
        String preference = normalizeSeatingPreference(seatingPreference);
        int duration = durationForParty(partySize);
        List<DiningTable> restaurantTables = tableRepository.findByRestaurantIdOrderByIdAsc(selectedRestaurant);
        List<Reservation> reservations = reservationRepository.findByDate(date);
        Instant nowInstant = Instant.now();
        List<ReservationHold> activeHolds = holdRepository.findAll().stream()
                .filter(hold -> hold.getStatus().equals("active"))
                .filter(hold -> hold.getExpiresAt().isAfter(nowInstant))
                .filter(hold -> hold.getDate().equals(date))
                .toList();
        LocalDateTime now = LocalDateTime.now(restaurantTimeZone);
        LocalDateTime earliest = now.plusMinutes(minimumLeadMinutes);
        LocalDateTime latest = now.plusDays(bookingWindowDays);
        List<AvailabilitySlotResponse> slots = new ArrayList<>();

        for (LocalTime time = openTime; !time.isAfter(closeTime.minusMinutes(duration));
             time = time.plusMinutes(slotInterval)) {
            LocalDateTime requested = LocalDateTime.of(date, time);
            boolean inBookingWindow = !requested.isBefore(earliest) && !requested.isAfter(latest);
            boolean closed = isClosed(selectedRestaurant, date, time, partySize);
            boolean available = inBookingWindow && !closed
                    && hasAvailableTable(restaurantTables, reservations, activeHolds,
                            selectedRestaurant, time, partySize, preference);
            slots.add(new AvailabilitySlotResponse(time.format(TIME_FORMAT), available));
        }
        return slots;
    }

    @Transactional(readOnly = true)
    public ReservationReportResponse getReport(LocalDate startDate, LocalDate endDate) {
        return getReport(null, startDate, endDate);
    }

    @Transactional(readOnly = true)
    public ReservationReportResponse getReport(String restaurantId, LocalDate startDate, LocalDate endDate) {
        validateReportPeriod(startDate, endDate);
        List<Reservation> reservations = reservationRepository.findByDateBetweenOrderByDateAscTimeAsc(startDate, endDate)
                .stream()
                .filter(reservation -> restaurantId == null || reservation.getRestaurantId().equals(restaurantId))
                .toList();
        Map<String, Long> counts = reservations.stream()
                .collect(java.util.stream.Collectors.groupingBy(Reservation::getStatus,
                        java.util.TreeMap::new, java.util.stream.Collectors.counting()));
        long tableCount = restaurantId == null ? tableRepository.count()
                : tableRepository.findByRestaurantIdOrderByIdAsc(restaurantId).size();
        long totalTableMinutes = Math.max(1, tableCount
                * java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate.plusDays(1))
                * (minutes(closeTime) - minutes(openTime)));
        long reservedMinutes = reservations.stream()
                .filter(reservation -> ACTIVE_STATUSES.contains(reservation.getStatus()))
                .mapToLong(Reservation::getDurationMinutes)
                .sum();
        return new ReservationReportResponse(startDate, endDate, reservations.size(), counts,
                Math.min(100.0, reservedMinutes * 100.0 / totalTableMinutes),
                percentage(counts.getOrDefault("cancelled", 0L), reservations.size()),
                percentage(counts.getOrDefault("no_show", 0L), reservations.size()));
    }

    @Transactional(readOnly = true)
    public String getReservationCsv(LocalDate startDate, LocalDate endDate) {
        validateReportPeriod(startDate, endDate);
        StringBuilder csv = new StringBuilder("id,date,time,restaurant,customer,contact,party_size,table,status,source,confirmation_code\r\n");
        reservationRepository.findByDateBetweenOrderByDateAscTimeAsc(startDate, endDate).forEach(reservation ->
                csv.append(csvValue(String.valueOf(reservation.getId()))).append(',')
                        .append(csvValue(reservation.getDate().toString())).append(',')
                        .append(csvValue(reservation.getTime().format(TIME_FORMAT))).append(',')
                        .append(csvValue(reservation.getRestaurantName())).append(',')
                        .append(csvValue(reservation.getName())).append(',')
                        .append(csvValue(reservation.getContact())).append(',')
                        .append(reservation.getPartySize()).append(',')
                        .append(csvValue(reservation.getTable().getName())).append(',')
                        .append(csvValue(reservation.getStatus())).append(',')
                        .append(csvValue(reservation.getBookingSource())).append(',')
                        .append(csvValue(reservation.getConfirmationCode())).append("\r\n"));
        return csv.toString();
    }

    private void validateReportPeriod(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || endDate.isBefore(startDate)
                || java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) > 366) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a valid report range of at most 367 days");
        }
    }

    private double percentage(long value, long total) {
        return total == 0 ? 0 : Math.round(value * 10000.0 / total) / 100.0;
    }

    private String csvValue(String value) {
        String safe = value == null ? "" : value;
        if (!safe.isEmpty() && "=+-@".indexOf(safe.charAt(0)) >= 0) safe = "'" + safe;
        return "\"" + safe.replace("\"", "\"\"") + "\"";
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
    public ReservationResponse getById(long id, Authentication authentication, String confirmationCode) {
        Reservation reservation = findReservation(id);
        assertReservationAccess(reservation, authentication, confirmationCode);
        return toResponse(reservation);
    }

    @Transactional
    public ReservationResponse update(
            long id,
            ReservationUpdateRequest request,
            Authentication authentication,
            String confirmationCode
    ) {
        Reservation reservation = findReservation(id);
        assertReservationAccess(reservation, authentication, confirmationCode);
        if (Set.of("seated", "cancelled").contains(reservation.getStatus())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot modify this reservation");
        }
        validateTime(request.time(), request.partySize());
        validateBookingWindow(request.date(), request.time());
        validateOpen(reservation.getRestaurantId(), request.date(), request.time(), request.partySize());
        DiningTable table = findAvailableTable(
                reservation.getRestaurantId(),
                request.date(),
                request.time(),
                request.partySize(),
                reservation.getId(),
                null,
                reservation.getSeatingPreference()
        );
        reservation.setName(request.name().trim());
        reservation.setContact(request.contact().trim());
        reservation.setPartySize(request.partySize());
        reservation.setDate(request.date());
        reservation.setTime(request.time());
        reservation.setSpecialRequests(request.specialRequests() == null ? "" : request.specialRequests().trim());
        reservation.setDurationMinutes(durationForParty(request.partySize()));
        reservation.setTable(table);
        reservation.setStatus("pending");
        return toResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse cancel(long id, Authentication authentication, String confirmationCode) {
        Reservation reservation = findReservation(id);
        assertReservationAccess(reservation, authentication, confirmationCode);
        if (reservation.getStatus().equals("seated")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot cancel a seated reservation");
        }
        boolean staff = authentication != null && !isAnonymous(authentication)
                && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().matches("ROLE_(ADMIN|MANAGER|HOST)"));
        if (!staff && LocalDateTime.now(restaurantTimeZone)
                .plusHours(cancellationDeadlineHours)
                .isAfter(LocalDateTime.of(reservation.getDate(), reservation.getTime()))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cancellation is closed within "
                    + cancellationDeadlineHours + " hours of the reservation");
        }
        reservation.setStatus("cancelled");
        if (reservation.getCheckedInAt() != null) reservation.setSeatingEndedAt(java.time.Instant.now());
        reservation.getTable().setOccupied(false);
        reservation.getTable().setOperationalStatus("available");
        return toResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse updateStatus(long id, String status) {
        if (!VALID_STATUSES.contains(status)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a valid reservation status");
        }
        Reservation reservation = findReservation(id);
        reservation.setStatus(status);
        if (status.equals("arrived")) {
            reservation.setCheckedInAt(java.time.Instant.now());
        } else if (status.equals("seated")) {
            reservation.getTable().setOccupied(true);
            reservation.getTable().setOperationalStatus("occupied");
            if (reservation.getCheckedInAt() == null) reservation.setCheckedInAt(java.time.Instant.now());
            reservation.setSeatingStartedAt(java.time.Instant.now());
        } else if (Set.of("completed", "cancelled", "rejected", "no_show").contains(status)) {
            reservation.getTable().setOccupied(false);
            reservation.getTable().setOperationalStatus("available");
            if (status.equals("completed")) reservation.setSeatingEndedAt(java.time.Instant.now());
        }
        return toResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse updateStaffReservationStatus(long id, String status, String restaurantId) {
        Reservation reservation = findReservation(id);
        if (restaurantId != null && !reservation.getRestaurantId().equals(restaurantId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Reservation not found");
        }
        return updateStatus(id, status);
    }

    @Transactional
    public TableResponse addTable(String name, int capacity) {
        return addTable(name, capacity, "indoor", "standard");
    }

    @Transactional
    public TableResponse addTable(String name, int capacity, String location, String type) {
        return addTable(name, capacity, location, type, "the-reserve");
    }

    @Transactional
    public TableResponse addTable(String name, int capacity, String location, String type, String restaurantId) {
        if (!RESTAURANTS.containsKey(restaurantId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a valid restaurant");
        }
        String normalizedName = name.trim();
        if (tableRepository.findByNameIgnoreCase(normalizedName).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "A table with that name already exists");
        }
        DiningTable table = new DiningTable(normalizedName, capacity);
        table.setRestaurantId(restaurantId);
        table.setLocation(normalizeTableLocation(location));
        table.setType(normalizeTableType(type));
        return toTableResponse(tableRepository.save(table));
    }

    @Transactional
    public TableResponse updateTable(long id, String name, int capacity) {
        return updateTable(id, name, capacity, null, null);
    }

    @Transactional
    public TableResponse updateTable(long id, String name, int capacity, String location, String type) {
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
        if (location != null) table.setLocation(normalizeTableLocation(location));
        if (type != null) table.setType(normalizeTableType(type));
        return toTableResponse(tableRepository.save(table));
    }

    private String normalizeTableLocation(String location) {
        String normalized = location == null || location.isBlank() ? "indoor" : location.trim().toLowerCase(java.util.Locale.ROOT);
        if (!Set.of("indoor", "outdoor", "bar").contains(normalized)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a valid table location");
        }
        return normalized;
    }

    private String normalizeTableType(String type) {
        String normalized = type == null || type.isBlank() ? "standard" : type.trim().toLowerCase(java.util.Locale.ROOT);
        if (!Set.of("standard", "booth", "accessible", "private").contains(normalized)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a valid table type");
        }
        return normalized;
    }

    @Transactional
    public TableResponse updateTableStatus(long id, String status) {
        return updateTableStatus(id, status, null);
    }

    @Transactional
    public TableResponse updateTableStatus(long id, String status, String restaurantId) {
        if (!Set.of("available", "reserved", "occupied", "cleaning").contains(status)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a valid table status");
        }
        DiningTable table = tableRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Table not found"));
        if (restaurantId != null && !table.getRestaurantId().equals(restaurantId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Table not found");
        }
        table.setOperationalStatus(status);
        table.setOccupied(status.equals("occupied"));
        return toTableResponse(tableRepository.save(table));
    }

    @Transactional(readOnly = true)
    public List<RestaurantClosureResponse> getClosures() {
        return closureRepository.findAll().stream()
                .sorted(java.util.Comparator.comparing(RestaurantClosure::getStartsAt))
                .map(this::toClosureResponse).toList();
    }

    @Transactional
    public RestaurantClosureResponse createClosure(RestaurantClosureRequest request) {
        if (!RESTAURANTS.containsKey(request.restaurantId())
                || !request.startsAt().isBefore(request.endsAt())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a valid restaurant and closure range");
        }
        return toClosureResponse(closureRepository.save(new RestaurantClosure(request.restaurantId(),
                request.startsAt(), request.endsAt(), request.reason().trim())));
    }

    @Transactional
    public void deleteClosure(long id) {
        if (!closureRepository.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Closure not found");
        }
        closureRepository.deleteById(id);
    }

    private DiningTable findAvailableTable(
            String restaurantId,
            LocalDate date,
            LocalTime time,
            int partySize,
            Long excludeReservationId,
            String excludeHoldToken,
            String seatingPreference
    ) {
        List<Reservation> reservationsForDate = reservationRepository.findByDate(date);
        List<ReservationHold> activeHolds = holdRepository.findAll().stream()
                .filter(hold -> hold.getStatus().equals("active"))
                .filter(hold -> hold.getExpiresAt().isAfter(Instant.now()))
                .filter(hold -> hold.getDate().equals(date))
                .toList();
        return findAvailableTable(tableRepository.findAllForBookingUpdate(), reservationsForDate, activeHolds,
                restaurantId, time, partySize, excludeReservationId, excludeHoldToken, seatingPreference)
                .orElseThrow(() -> new ApiException(HttpStatus.CONFLICT, "No available tables for that time and party size"));
    }

    private boolean hasAvailableTable(
            List<DiningTable> tables,
            List<Reservation> reservations,
            List<ReservationHold> holds,
            String restaurantId,
            LocalTime time,
            int partySize,
            String seatingPreference
    ) {
        return findAvailableTable(tables, reservations, holds, restaurantId, time,
                partySize, null, null, seatingPreference).isPresent();
    }

    private Optional<DiningTable> findAvailableTable(
            List<DiningTable> tables,
            List<Reservation> reservations,
            List<ReservationHold> holds,
            String restaurantId,
            LocalTime time,
            int partySize,
            Long excludeReservationId,
            String excludeHoldToken,
            String seatingPreference
    ) {
        int start = minutes(time);
        int duration = durationForParty(partySize);
        int end = start + duration;
        return tables.stream()
                .filter(table -> table.getCapacity() >= partySize)
                .filter(table -> table.getRestaurantId().equals(restaurantId))
                .filter(table -> seatingPreference.equals("any") || table.getLocation().equalsIgnoreCase(seatingPreference))
                .filter(table -> reservations.stream().noneMatch(reservation ->
                        (excludeReservationId == null || !reservation.getId().equals(excludeReservationId))
                                && reservation.getTable().getId().equals(table.getId())
                                && reservation.getRestaurantId().equals(restaurantId)
                                && ACTIVE_STATUSES.contains(reservation.getStatus())
                                && start < minutes(reservation.getTime()) + reservation.getDurationMinutes()
                                && end > minutes(reservation.getTime())
                ))
                .filter(table -> holds.stream().noneMatch(hold ->
                        !hold.getToken().equals(excludeHoldToken)
                                && hold.getRestaurantId().equals(restaurantId)
                                && hold.getTable().getId().equals(table.getId())
                                && start < minutes(hold.getTime()) + durationForParty(hold.getPartySize())
                                && end > minutes(hold.getTime())))
                .findFirst();
    }

    private boolean hasAvailableTable(String restaurantId, LocalDate date, LocalTime time, int partySize, String preference) {
        try {
            findAvailableTable(restaurantId, date, time, partySize, null, null, preference);
            return true;
        } catch (ApiException exception) {
            if (exception.getStatus() == HttpStatus.CONFLICT) return false;
            throw exception;
        }
    }

    private void validateOpen(String restaurantId, LocalDate date, LocalTime time, int partySize) {
        if (isClosed(restaurantId, date, time, partySize)) {
            throw new ApiException(HttpStatus.CONFLICT, "The restaurant is closed during that time");
        }
    }

    private boolean isClosed(String restaurantId, LocalDate date, LocalTime time, int partySize) {
        LocalDateTime requestedStart = LocalDateTime.of(date, time);
        LocalDateTime requestedEnd = requestedStart.plusMinutes(durationForParty(partySize));
        return !closureRepository.findByRestaurantIdAndStartsAtLessThanAndEndsAtGreaterThan(
                restaurantId, requestedEnd, requestedStart).isEmpty();
    }

    private void validateTime(LocalTime time, int partySize) {
        int duration = durationForParty(partySize);
        if (time.getSecond() != 0 || time.getNano() != 0
                || time.isBefore(openTime)
                || !time.isBefore(closeTime.minusMinutes(duration))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Time outside restaurant hours");
        }
        int difference = minutes(time) - minutes(openTime);
        if (difference % slotInterval != 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid time slot");
        }
    }

    private int durationForParty(int partySize) {
        if (partySize <= 2) return shortPartyDurationMinutes;
        if (partySize >= 7) return largePartyDurationMinutes;
        return diningDurationMinutes;
    }

    private String normalizeSeatingPreference(String preference) {
        if (preference == null || preference.isBlank()) return "any";
        String normalized = preference.trim().toLowerCase(java.util.Locale.ROOT);
        if (!Set.of("any", "indoor", "outdoor", "bar").contains(normalized)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a valid seating preference");
        }
        return normalized;
    }

    private void validateBookingWindow(LocalDate date, LocalTime time) {
        LocalDateTime requested = LocalDateTime.of(date, time);
        LocalDateTime now = LocalDateTime.now(restaurantTimeZone);
        if (requested.isBefore(now.plusMinutes(minimumLeadMinutes))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Reservations must be made at least "
                    + minimumLeadMinutes + " minutes in advance");
        }
        if (requested.isAfter(now.plusDays(bookingWindowDays))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Reservations can only be made up to "
                    + bookingWindowDays + " days in advance");
        }
    }

    private int minutes(LocalTime time) {
        return time.getHour() * 60 + time.getMinute();
    }

    private RestaurantResponse restaurantResponse() {
        return new RestaurantResponse(
                restaurantName,
                openTime.format(TIME_FORMAT),
                closeTime.format(TIME_FORMAT),
                slotInterval,
                diningDurationMinutes,
                shortPartyDurationMinutes,
                largePartyDurationMinutes,
                restaurantTimeZone.getId()
        );
    }

    private Reservation findReservation(long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Not found"));
    }

    private void assertReservationAccess(
            Reservation reservation,
            Authentication authentication,
            String confirmationCode
    ) {
        if (authentication != null && !isAnonymous(authentication)) {
            if (authentication.getAuthorities().stream().anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"))) {
                return;
            }
            if (reservation.getUser() != null
                    && reservation.getUser().getEmail().equalsIgnoreCase(authentication.getName())) {
                return;
            }
        }
        String storedCode = reservation.getConfirmationCode();
        if (storedCode != null && confirmationCode != null
                && MessageDigest.isEqual(storedCode.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                confirmationCode.getBytes(java.nio.charset.StandardCharsets.UTF_8))) {
            return;
        }
        throw new ApiException(HttpStatus.UNAUTHORIZED, "A valid account session or confirmation code is required");
    }

    private boolean isAnonymous(Authentication authentication) {
        return authentication instanceof AnonymousAuthenticationToken;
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
                reservation.getCreatedAt(),
                reservation.getConfirmationCode(),
                reservation.getSeatingPreference(),
                reservation.getBookingSource(),
                reservation.getCheckedInAt(),
                reservation.getSeatingStartedAt(),
                reservation.getSeatingEndedAt(),
                reservation.getDurationMinutes()
        );
    }

    private TableResponse toTableResponse(DiningTable table) {
        return new TableResponse(table.getId(), table.getName(), table.getCapacity(), table.isOccupied(),
                table.getLocation(), table.getType(), table.getOperationalStatus(), table.getRestaurantId());
    }

    private UserResponse toUserResponse(AppUser user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getPhone(),
                user.getRole(), user.getCreatedAt(), user.getRestaurantId());
    }

    private RestaurantClosureResponse toClosureResponse(RestaurantClosure closure) {
        return new RestaurantClosureResponse(closure.getId(), closure.getRestaurantId(), closure.getStartsAt(),
                closure.getEndsAt(), closure.getReason(), closure.getCreatedAt());
    }
}
