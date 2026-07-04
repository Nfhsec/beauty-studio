package com.beautyglow.service;

import com.beautyglow.Main;
import com.beautyglow.model.*;
import com.beautyglow.util.IdGenerator;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service layer for transaction operations.
 * Handles cart management, total calculations, and transaction saving.
 */
public class TransactionService {

    /**
     * Creates a new transaction with the given details.
     */
    public Transaction createTransaction(Customer customer, Employee employee) {
        Transaction transaction = new Transaction();
        transaction.setId(IdGenerator.generateTransactionId());
        transaction.setCustomer(customer);
        transaction.setEmployee(employee);
        transaction.setDateTime(LocalDateTime.now());
        return transaction;
    }

    /**
     * Adds a treatment item to the transaction.
     */
    public void addItem(Transaction transaction, Treatment treatment, int quantity) {
        TransactionItem item = new TransactionItem(
                IdGenerator.generateItemId(),
                treatment,
                quantity
        );
        transaction.addItem(item);
    }

    /**
     * Removes an item from the transaction.
     */
    public void removeItem(Transaction transaction, int index) {
        transaction.removeItem(index);
    }

    /**
     * Calculates the current total of the transaction.
     */
    public double calculateTotal(Transaction transaction) {
        transaction.calculateTotal();
        return transaction.getTotal();
    }

    /**
     * Sets payment and calculates change.
     */
    public double calculateChange(Transaction transaction, double paymentAmount) {
        transaction.setPaymentAmount(paymentAmount);
        return transaction.getChange();
    }

    /**
     * Validates that the transaction is ready to be saved.
     */
    public String validateTransaction(Transaction transaction, double paymentAmount) {
        if (transaction.getCustomer() == null) {
            return "Pelanggan harus dipilih";
        }
        if (transaction.getItems().isEmpty()) {
            return "Minimal harus ada 1 treatment";
        }
        if (paymentAmount < transaction.getTotal()) {
            return "Jumlah pembayaran kurang dari total";
        }
        return null;
    }

    /**
     * Saves the transaction to the data store.
     */
    public Transaction saveTransaction(Transaction transaction) {
        Main.transactionDao.save(transaction);
        return transaction;
    }

    /**
     * Gets all available customers.
     */
    public List<Customer> getAllCustomers() {
        return Main.customerDao.findAll();
    }

    /**
     * Gets all active employees.
     */
    public List<Employee> getActiveEmployees() {
        return Main.employeeDao.findActive();
    }

    /**
     * Gets all treatments.
     */
    public List<Treatment> getAllTreatments() {
        return Main.treatmentDao.findAll();
    }

    /**
     * Formats the transaction as a receipt string.
     */
    public String formatReceipt(Transaction transaction) {
        StringBuilder sb = new StringBuilder();
        sb.append("================================\n");
        sb.append("         BEAUTYGLOW STUDIO\n");
        sb.append("================================\n");
        sb.append("Jl. Beauty No. 1, Jakarta\n");
        sb.append("Telp: 021-12345678\n");
        sb.append("--------------------------------\n");

        sb.append(String.format("No. Transaksi : %s\n", transaction.getId()));
        sb.append(String.format("Tanggal        : %s\n",
                transaction.getDateTime().toString().replace("T", " ")));
        sb.append(String.format("Pelanggan      : %s\n",
                transaction.getCustomer() != null ? transaction.getCustomer().getName() : "-"));
        if (transaction.getEmployee() != null) {
            sb.append(String.format("Terapis        : %s\n", transaction.getEmployee().getName()));
        }
        sb.append("--------------------------------\n");
        sb.append("RINCIAN TREATMENT\n");

        for (TransactionItem item : transaction.getItems()) {
            sb.append(String.format("%s\n", item.getTreatment().getName()));
            sb.append(String.format("  %d x Rp %,.0f    Rp %,.0f\n",
                    item.getQuantity(),
                    item.getTreatment().getPrice(),
                    item.getSubtotal()));
        }

        sb.append("--------------------------------\n");
        sb.append(String.format("TOTAL           : Rp %,.0f\n", transaction.getTotal()));
        sb.append(String.format("BAYAR           : Rp %,.0f\n", transaction.getPaymentAmount()));
        sb.append(String.format("KEMBALI         : Rp %,.0f\n", transaction.getChange()));
        sb.append("================================\n");
        sb.append("   Terima Kasih & Selamat Beristirahat\n");
        sb.append("================================\n");

        return sb.toString();
    }
}
