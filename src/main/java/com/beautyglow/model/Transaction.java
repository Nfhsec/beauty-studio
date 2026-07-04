package com.beautyglow.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a beauty service transaction (booking + payment).
 * Contains customer, employee, treatments, and payment details.
 */
public class Transaction {
    private String id;
    private LocalDateTime dateTime;
    private Customer customer;
    private Employee employee; // Assigned terapis
    private List<TransactionItem> items;
    private double total;
    private double paymentAmount;
    private double change;

    public Transaction() {
        this.items = new ArrayList<>();
        this.dateTime = LocalDateTime.now();
    }

    public Transaction(String id, Customer customer, Employee employee) {
        this.id = id;
        this.dateTime = LocalDateTime.now();
        this.customer = customer;
        this.employee = employee;
        this.items = new ArrayList<>();
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public List<TransactionItem> getItems() {
        return items;
    }

    public void setItems(List<TransactionItem> items) {
        this.items = items;
    }

    public void addItem(TransactionItem item) {
        this.items.add(item);
        calculateTotal();
    }

    public void removeItem(int index) {
        if (index >= 0 && index < items.size()) {
            items.remove(index);
            calculateTotal();
        }
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public double getPaymentAmount() {
        return paymentAmount;
    }

    public void setPaymentAmount(double paymentAmount) {
        this.paymentAmount = paymentAmount;
        calculateChange();
    }

    public double getChange() {
        return change;
    }

    public void setChange(double change) {
        this.change = change;
    }

    /**
     * Recalculates total from all transaction items.
     */
    public void calculateTotal() {
        this.total = items.stream()
                .mapToDouble(TransactionItem::getSubtotal)
                .sum();
    }

    /**
     * Calculates change based on payment amount and total.
     */
    public void calculateChange() {
        this.change = this.paymentAmount - this.total;
    }
}
