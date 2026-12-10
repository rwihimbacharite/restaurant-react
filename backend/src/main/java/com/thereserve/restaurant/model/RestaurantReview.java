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

@Entity
@Table(name = "restaurant_reviews")
public class RestaurantReview {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "restaurant_id", nullable = false, length = 50)
    private String restaurantId;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;
    @Column(nullable = false)
    private int rating;
    @Column(nullable = false, length = 2000)
    private String comment;
    @Column(nullable = false, length = 20)
    private String status = "published";
    @Column(name = "restaurant_response", length = 2000)
    private String restaurantResponse;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected RestaurantReview() { }
    public RestaurantReview(String restaurantId, AppUser user, int rating, String comment) {
        this.restaurantId = restaurantId;
        this.user = user;
        this.rating = rating;
        this.comment = comment;
    }
    public Long getId() { return id; }
    public String getRestaurantId() { return restaurantId; }
    public AppUser getUser() { return user; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRestaurantResponse() { return restaurantResponse; }
    public void setRestaurantResponse(String restaurantResponse) { this.restaurantResponse = restaurantResponse; }
    public Instant getCreatedAt() { return createdAt; }
}
