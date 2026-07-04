package com.beautyglow.dao;

import com.beautyglow.model.Employee;
import java.util.List;

/**
 * Data Access Object interface for Employee entities.
 * Implementations can be swapped between in-memory and database backends.
 */
public interface EmployeeDao {

    /**
     * Adds a new employee to the data store.
     */
    void add(Employee employee);

    /**
     * Updates an existing employee's information.
     */
    void update(Employee employee);

    /**
     * Deletes an employee by ID.
     */
    void delete(String id);

    /**
     * Finds an employee by ID.
     */
    Employee findById(String id);

    /**
     * Returns all employees in the data store.
     */
    List<Employee> findAll();

    /**
     * Searches employees by name or position.
     */
    List<Employee> search(String keyword);

    /**
     * Returns only active (non-deleted) employees.
     */
    List<Employee> findActive();

    /**
     * Toggles the active status of an employee.
     */
    void toggleActive(String id);
}
