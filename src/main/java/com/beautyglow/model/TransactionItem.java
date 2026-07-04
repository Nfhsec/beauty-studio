package com.beautyglow.model;

/**
 * Represents a line item in a transaction (treatment + quantity + subtotal).
 */
public class TransactionItem {
    private String id;
    private Treatment treatment;
    private int quantity;
    private double subtotal;

    public TransactionItem() {
    }

    public TransactionItem(String id, Treatment treatment, int quantity) {
        this.id = id;
        this.treatment = treatment;
        this.quantity = quantity;
        this.subtotal = treatment.getPrice() * quantity;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Treatment getTreatment() {
        return treatment;
    }

    public void setTreatment(Treatment treatment) {
        this.treatment = treatment;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
        if (this.treatment != null) {
            this.subtotal = this.treatment.getPrice() * quantity;
        }
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    /**
     * Recalculates subtotal based on treatment price and quantity.
     */
    public void calculateSubtotal() {
        if (treatment != null) {
            this.subtotal = treatment.getPrice() * quantity;
        }
    }
}
