package com.beautyglow.model;

/**
 * Represents a customer (pelanggan) of the beauty studio.
 * Contains personal information for booking and transaction records.
 */
public class Customer {
    private String id;
    private String name;
    private String phone;
    private String address;
    private String gender; // L = Laki-laki, P = Perempuan
    private String registrationDate;

    public Customer() {
    }

    public Customer(String id, String name, String phone, String address) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.address = address;
    }

    public Customer(String id, String name, String phone, String address, String gender, String registrationDate) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.gender = gender;
        this.registrationDate = registrationDate;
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(String registrationDate) {
        this.registrationDate = registrationDate;
    }

    @Override
    public String toString() {
        return name + " (" + phone + ")";
    }
}
