package com.beautyglow.dao;

import com.beautyglow.model.Treatment;
import java.util.List;

/**
 * Data Access Object interface for Treatment entities.
 * Implementations can be swapped between in-memory and database backends.
 */
public interface TreatmentDao {

    /**
     * Adds a new treatment to the data store.
     */
    void add(Treatment treatment);

    /**
     * Updates an existing treatment's information.
     */
    void update(Treatment treatment);

    /**
     * Deletes a treatment by ID.
     */
    void delete(String id);

    /**
     * Finds a treatment by ID.
     */
    Treatment findById(String id);

    /**
     * Returns all treatments in the data store.
     */
    List<Treatment> findAll();

    /**
     * Searches treatments by name or category.
     */
    List<Treatment> search(String keyword);

    /**
     * Returns all unique categories.
     */
    List<String> findAllCategories();

    /**
     * Returns treatments in a specific category.
     */
    List<Treatment> findByCategory(String category);
}
