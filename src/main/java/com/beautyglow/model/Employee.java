package com.beautyglow.model;

/**
 * Represents an employee (pegawai/terapis) working at the beauty studio.
 * Contains position and contact information.
 */
public class Employee {
    private String id;
    private String name;
    private String position; // Terapis, Kasir, etc.
    private String phone;
    private boolean active; // Status aktif

    public Employee() {
        this.active = true;
    }

    public Employee(String id, String name, String position, String phone) {
        this.id = id;
        this.name = name;
        this.position = position;
        this.phone = phone;
        this.active = true;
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

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return name + " (" + position + ")";
    }
}
