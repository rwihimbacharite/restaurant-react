package com.thereserve.restaurant.model;

import jakarta.persistence.Embeddable;

@Embeddable
public class PreorderItem {
    private String name;
    private int quantity;

    protected PreorderItem() {
    }

    public PreorderItem(String name, int quantity) {
        this.name = name;
        this.quantity = quantity;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }
}
