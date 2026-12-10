package com.thereserve.restaurant.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "reservations")
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 120)
    private String contact;

    @Column(name = "party_size", nullable = false)
    private int partySize;

    @Column(name = "reservation_date", nullable = false)
    private LocalDate date;

    @Column(name = "reservation_time", nullable = false)
    private LocalTime time;

    @Column(name = "restaurant_id", nullable = false, length = 50)
    private String restaurantId;

    @Column(name = "restaurant_name", nullable = false, length = 100)
    private String restaurantName;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "reservation_preorders", joinColumns = @JoinColumn(name = "reservation_id"))
    @OrderColumn(name = "item_order")
    private List<PreorderItem> preorder = new ArrayList<>();

    @Column(name = "special_requests", nullable = false, length = 1000)
    private String specialRequests = "";

    @Column(name = "confirmation_code", unique = true, length = 32)
    private String confirmationCode = UUID.randomUUID().toString().replace("-", "");

    @ManyToOne(optional = false)
    @JoinColumn(name = "table_id", nullable = false)
    private DiningTable table;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private AppUser user;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "seating_preference", nullable = false, length = 40,
            columnDefinition = "varchar(40) default 'any'")
    private String seatingPreference = "any";

    @Column(name = "booking_source", nullable = false, length = 30,
            columnDefinition = "varchar(30) default 'online'")
    private String bookingSource = "online";

    @Column(name = "checked_in_at")
    private Instant checkedInAt;

    @Column(name = "seating_started_at")
    private Instant seatingStartedAt;

    @Column(name = "seating_ended_at")
    private Instant seatingEndedAt;

    @Column(name = "duration_minutes", nullable = false,
            columnDefinition = "integer default 120")
    private int durationMinutes = 120;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public Reservation() {
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public int getPartySize() {
        return partySize;
    }

    public void setPartySize(int partySize) {
        this.partySize = partySize;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public String getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(String restaurantId) {
        this.restaurantId = restaurantId;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }

    public List<PreorderItem> getPreorder() {
        return preorder;
    }

    public void setPreorder(List<PreorderItem> preorder) {
        this.preorder = preorder;
    }

    public String getSpecialRequests() {
        return specialRequests;
    }

    public String getConfirmationCode() {
        return confirmationCode;
    }

    public void setSpecialRequests(String specialRequests) {
        this.specialRequests = specialRequests;
    }

    public DiningTable getTable() {
        return table;
    }

    public void setTable(DiningTable table) {
        this.table = table;
    }

    public AppUser getUser() {
        return user;
    }

    public void setUser(AppUser user) {
        this.user = user;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public String getSeatingPreference() { return seatingPreference; }
    public void setSeatingPreference(String seatingPreference) { this.seatingPreference = seatingPreference; }
    public String getBookingSource() { return bookingSource; }
    public void setBookingSource(String bookingSource) { this.bookingSource = bookingSource; }
    public Instant getCheckedInAt() { return checkedInAt; }
    public void setCheckedInAt(Instant checkedInAt) { this.checkedInAt = checkedInAt; }
    public Instant getSeatingStartedAt() { return seatingStartedAt; }
    public void setSeatingStartedAt(Instant seatingStartedAt) { this.seatingStartedAt = seatingStartedAt; }
    public Instant getSeatingEndedAt() { return seatingEndedAt; }
    public void setSeatingEndedAt(Instant seatingEndedAt) { this.seatingEndedAt = seatingEndedAt; }
    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }
}
