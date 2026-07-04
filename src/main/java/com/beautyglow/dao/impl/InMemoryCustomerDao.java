package com.beautyglow.dao.impl;

import com.beautyglow.dao.CustomerDao;
import com.beautyglow.model.Customer;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * In-memory implementation of CustomerDao using ArrayList.
 * Can be replaced with MySqlCustomerDao without changing any other code.
 */
public class InMemoryCustomerDao implements CustomerDao {

    private final List<Customer> customers = new ArrayList<>();

    @Override
    public void add(Customer customer) {
        customers.add(customer);
    }

    @Override
    public void update(Customer customer) {
        for (int i = 0; i < customers.size(); i++) {
            if (customers.get(i).getId().equals(customer.getId())) {
                customers.set(i, customer);
                return;
            }
        }
    }

    @Override
    public void delete(String id) {
        customers.removeIf(c -> c.getId().equals(id));
    }

    @Override
    public Customer findById(String id) {
        return customers.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<Customer> findAll() {
        return new ArrayList<>(customers);
    }

    @Override
    public List<Customer> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }

        String lowerKeyword = keyword.toLowerCase().trim();
        return customers.stream()
                .filter(c -> c.getName().toLowerCase().contains(lowerKeyword) ||
                            c.getPhone().contains(lowerKeyword) ||
                            (c.getAddress() != null && c.getAddress().toLowerCase().contains(lowerKeyword)))
                .collect(Collectors.toList());
    }
}
