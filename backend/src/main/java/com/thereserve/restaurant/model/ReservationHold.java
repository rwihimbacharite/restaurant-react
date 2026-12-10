package com.thereserve.restaurant.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "reservation_holds")
public class ReservationHold {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String token;

    @Column(name = "restaurant_id", nullable = false, length = 50)
    private String restaurantId;

    @Column(name = "reservation_date", nullable = false)
    private LocalDate date;

    @Column(name = "reservation_time", nullable = false)
    private LocalTime time;

    @Column(name = "party_size", nullable = false)
    private int partySize;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", nullable = false)
    private DiningTable table;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(nullable = false, length = 20)
    private String status;

    protected ReservationHold() {
    }

    public ReservationHold(String token, String restaurantId, LocalDate date, LocalTime time,
                           int partySize, DiningTable table, Instant expiresAt) {
        this.token = token;
        this.restaurantId = restaurantId;
        this.date = date;
        this.time = time;
        this.partySize = partySize;
        this.table = table;
        this.expiresAt = expiresAt;
        this.status = "active";
    }

    public Long getId() { return id; }
    public String getToken() { return token; }
    public String getRestaurantId() { return restaurantId; }
    public LocalDate getDate() { return date; }
    public LocalTime getTime() { return time; }
    public int getPartySize() { return partySize; }
    public DiningTable getTable() { return table; }
    public Instant getExpiresAt() { return expiresAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
