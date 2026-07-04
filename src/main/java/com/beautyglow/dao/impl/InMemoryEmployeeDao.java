package com.beautyglow.dao.impl;

import com.beautyglow.dao.EmployeeDao;
import com.beautyglow.model.Employee;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * In-memory implementation of EmployeeDao using ArrayList.
 * Can be replaced with MySqlEmployeeDao without changing any other code.
 */
public class InMemoryEmployeeDao implements EmployeeDao {

    private final List<Employee> employees = new ArrayList<>();

    @Override
    public void add(Employee employee) {
        employees.add(employee);
    }

    @Override
    public void update(Employee employee) {
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getId().equals(employee.getId())) {
                employees.set(i, employee);
                return;
            }
        }
    }

    @Override
    public void delete(String id) {
        // Soft delete - just mark as inactive
        Employee emp = findById(id);
        if (emp != null) {
            emp.setActive(false);
        }
    }

    @Override
    public Employee findById(String id) {
        return employees.stream()
                .filter(e -> e.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<Employee> findAll() {
        return new ArrayList<>(employees);
    }

    @Override
    public List<Employee> findActive() {
        return employees.stream()
                .filter(Employee::isActive)
                .collect(Collectors.toList());
    }

    @Override
    public List<Employee> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }

        String lowerKeyword = keyword.toLowerCase().trim();
        return employees.stream()
                .filter(e -> e.getName().toLowerCase().contains(lowerKeyword) ||
                            e.getPosition().toLowerCase().contains(lowerKeyword) ||
                            e.getPhone().contains(lowerKeyword))
                .collect(Collectors.toList());
    }

    @Override
    public void toggleActive(String id) {
        Employee emp = findById(id);
        if (emp != null) {
            emp.setActive(!emp.isActive());
        }
    }
}
