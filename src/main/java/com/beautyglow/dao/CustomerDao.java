package com.beautyglow.dao;

import com.beautyglow.model.Customer;
import java.util.List;

/**
 * Data Access Object interface for Customer entities.
 * Implementations can be swapped between in-memory and database backends.
 */
public interface CustomerDao {

    /**
     * Adds a new customer to the data store.
     */
    void add(Customer customer);

    /**
     * Updates an existing customer's information.
     * @param customer the customer with updated data
     */
    void update(Customer customer);

    /**
     * Deletes a customer by ID.
     * @param id the customer ID to delete
     */
    void delete(String id);

    /**
     * Finds a customer by ID.
     * @param id the customer ID
     * @return the customer or null if not found
     */
    Customer findById(String id);

    /**
     * Returns all customers in the data store.
     */
    List<Customer> findAll();

    /**
     * Searches customers by name or phone number.
     * @param keyword the search term
     * @return list of matching customers
     */
    List<Customer> search(String keyword);
}
