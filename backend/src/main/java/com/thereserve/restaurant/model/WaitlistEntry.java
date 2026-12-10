package com.thereserve.restaurant.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "waitlist_entries")
public class WaitlistEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;
    @Column(nullable = false, length = 120)
    private String contact;
    @Column(name = "restaurant_id", nullable = false, length = 50)
    private String restaurantId;
    @Column(name = "requested_date", nullable = false)
    private LocalDate date;
    @Column(name = "requested_time", nullable = false)
    private LocalTime time;
    @Column(name = "party_size", nullable = false)
    private int partySize;
    @Column(nullable = false, length = 20)
    private String status = "queued";
    @Column(name = "confirmation_code", nullable = false, unique = true, length = 32)
    private String confirmationCode = UUID.randomUUID().toString().replace("-", "");
    @Column(name = "offer_expires_at")
    private Instant offerExpiresAt;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected WaitlistEntry() { }

    public WaitlistEntry(String name, String contact, String restaurantId, LocalDate date, LocalTime time, int partySize) {
        this.name = name;
        this.contact = contact;
        this.restaurantId = restaurantId;
        this.date = date;
        this.time = time;
        this.partySize = partySize;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getContact() { return contact; }
    public String getRestaurantId() { return restaurantId; }
    public LocalDate getDate() { return date; }
    public LocalTime getTime() { return time; }
    public int getPartySize() { return partySize; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getConfirmationCode() { return confirmationCode; }
    public Instant getOfferExpiresAt() { return offerExpiresAt; }
    public void setOfferExpiresAt(Instant offerExpiresAt) { this.offerExpiresAt = offerExpiresAt; }
    public Instant getCreatedAt() { return createdAt; }
}
