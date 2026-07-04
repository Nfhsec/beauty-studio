package com.beautyglow.dao;

import com.beautyglow.model.Transaction;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Data Access Object interface for Transaction entities.
 * Implementations can be swapped between in-memory and database backends.
 */
public interface TransactionDao {

    /**
     * Saves a new transaction to the data store.
     */
    void save(Transaction transaction);

    /**
     * Finds a transaction by ID.
     */
    Transaction findById(String id);

    /**
     * Returns all transactions in the data store.
     */
    List<Transaction> findAll();

    /**
     * Returns transactions within a date range.
     */
    List<Transaction> findByDateRange(LocalDateTime start, LocalDateTime end);

    /**
     * Returns transactions for a specific customer.
     */
    List<Transaction> findByCustomer(String customerId);

    /**
     * Returns total revenue within a date range.
     */
    double getTotalRevenue(LocalDateTime start, LocalDateTime end);

    /**
     * Returns transaction count within a date range.
     */
    int getTransactionCount(LocalDateTime start, LocalDateTime end);
}
