package com.thereserve.restaurant.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Table(name = "restaurant_closures")
public class RestaurantClosure {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "restaurant_id", nullable = false, length = 50)
    private String restaurantId;
    @Column(name = "starts_at", nullable = false)
    private LocalDateTime startsAt;
    @Column(name = "ends_at", nullable = false)
    private LocalDateTime endsAt;
    @Column(nullable = false, length = 250)
    private String reason;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected RestaurantClosure() { }
    public RestaurantClosure(String restaurantId, LocalDateTime startsAt, LocalDateTime endsAt, String reason) {
        this.restaurantId = restaurantId;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.reason = reason;
    }
    public Long getId() { return id; }
    public String getRestaurantId() { return restaurantId; }
    public LocalDateTime getStartsAt() { return startsAt; }
    public LocalDateTime getEndsAt() { return endsAt; }
    public String getReason() { return reason; }
    public Instant getCreatedAt() { return createdAt; }
}
