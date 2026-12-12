package com.thereserve.restaurant.model;

import jakarta.persistence.Column;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Entity;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "app_users")
public class AppUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 160)
    private String email;

    @Column(nullable = false, length = 100)
    private String phone = "";

    @Column(name = "dietary_preferences", nullable = false, length = 1000, columnDefinition = "varchar(1000) default ''")
    private String dietaryPreferences = "";

    @Column(nullable = false, length = 1000, columnDefinition = "varchar(1000) default ''")
    private String allergies = "";

    @ElementCollection
    @CollectionTable(name = "app_user_favorite_restaurants", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "restaurant_id", nullable = false, length = 50)
    private Set<String> favoriteRestaurantIds = new LinkedHashSet<>();

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(nullable = false, length = 20)
    private String role;

    @Column(length = 50)
    private String restaurantId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected AppUser() {
    }

    public AppUser(String name, String email, String phone, String passwordHash, String role, Instant createdAt) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.passwordHash = passwordHash;
        this.role = role;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDietaryPreferences() {
        return dietaryPreferences;
    }

    public void setDietaryPreferences(String dietaryPreferences) {
        this.dietaryPreferences = dietaryPreferences;
    }

    public String getAllergies() {
        return allergies;
    }

    public void setAllergies(String allergies) {
        this.allergies = allergies;
    }

    public Set<String> getFavoriteRestaurantIds() {
        return favoriteRestaurantIds;
    }

    public void setFavoriteRestaurantIds(Set<String> favoriteRestaurantIds) {
        this.favoriteRestaurantIds = new LinkedHashSet<>(favoriteRestaurantIds);
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(String restaurantId) {
        this.restaurantId = restaurantId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
