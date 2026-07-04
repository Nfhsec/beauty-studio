package com.beautyglow.model;

/**
 * Represents a beauty treatment/service (treatment) offered by the studio.
 * Contains pricing and duration information.
 */
public class Treatment {
    private String id;
    private String name;
    private String category; // Facial, Massage, Hair, etc.
    private double price;
    private int durationMinutes;

    public Treatment() {
    }

    public Treatment(String id, String name, String category, double price, int durationMinutes) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.durationMinutes = durationMinutes;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    @Override
    public String toString() {
        return name + " - Rp " + String.format("%,.0f", price);
    }
}
