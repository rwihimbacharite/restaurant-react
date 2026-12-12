package com.thereserve.restaurant.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "dining_tables")
public class DiningTable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String name;

    @Column(nullable = false, length = 50, columnDefinition = "varchar(50) default 'the-reserve'")
    private String restaurantId = "the-reserve";

    @Column(nullable = false)
    private int capacity;

    @Column(nullable = false)
    private boolean occupied;

    @Column(nullable = false, length = 40, columnDefinition = "varchar(40) default 'indoor'")
    private String location = "indoor";

    @Column(nullable = false, length = 40, columnDefinition = "varchar(40) default 'standard'")
    private String type = "standard";

    @Column(nullable = false, length = 20, columnDefinition = "varchar(20) default 'available'")
    private String operationalStatus = "available";

    protected DiningTable() {
    }

    public DiningTable(String name, int capacity) {
        this.name = name;
        this.capacity = capacity;
        this.occupied = false;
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

    public int getCapacity() {
        return capacity;
    }

    public String getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(String restaurantId) {
        this.restaurantId = restaurantId;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getOperationalStatus() { return operationalStatus; }
    public void setOperationalStatus(String operationalStatus) { this.operationalStatus = operationalStatus; }
}
