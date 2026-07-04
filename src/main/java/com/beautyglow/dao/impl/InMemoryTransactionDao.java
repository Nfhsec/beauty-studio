package com.beautyglow.dao.impl;

import com.beautyglow.dao.TransactionDao;
import com.beautyglow.model.Transaction;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * In-memory implementation of TransactionDao using ArrayList.
 * Can be replaced with MySqlTransactionDao without changing any other code.
 */
public class InMemoryTransactionDao implements TransactionDao {

    private final List<Transaction> transactions = new ArrayList<>();

    @Override
    public void save(Transaction transaction) {
        transactions.add(transaction);
    }

    @Override
    public Transaction findById(String id) {
        return transactions.stream()
                .filter(t -> t.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<Transaction> findAll() {
        return new ArrayList<>(transactions);
    }

    @Override
    public List<Transaction> findByDateRange(LocalDateTime start, LocalDateTime end) {
        return transactions.stream()
                .filter(t -> !t.getDateTime().isBefore(start) && !t.getDateTime().isAfter(end))
                .collect(Collectors.toList());
    }

    @Override
    public List<Transaction> findByCustomer(String customerId) {
        return transactions.stream()
                .filter(t -> t.getCustomer() != null &&
                            t.getCustomer().getId().equals(customerId))
                .collect(Collectors.toList());
    }

    @Override
    public double getTotalRevenue(LocalDateTime start, LocalDateTime end) {
        return findByDateRange(start, end).stream()
                .mapToDouble(Transaction::getTotal)
                .sum();
    }

    @Override
    public int getTransactionCount(LocalDateTime start, LocalDateTime end) {
        return findByDateRange(start, end).size();
    }
}
