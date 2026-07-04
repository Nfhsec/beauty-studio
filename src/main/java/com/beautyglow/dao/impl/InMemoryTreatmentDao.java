package com.beautyglow.dao.impl;

import com.beautyglow.dao.TreatmentDao;
import com.beautyglow.model.Treatment;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * In-memory implementation of TreatmentDao using ArrayList.
 * Can be replaced with MySqlTreatmentDao without changing any other code.
 */
public class InMemoryTreatmentDao implements TreatmentDao {

    private final List<Treatment> treatments = new ArrayList<>();

    @Override
    public void add(Treatment treatment) {
        treatments.add(treatment);
    }

    @Override
    public void update(Treatment treatment) {
        for (int i = 0; i < treatments.size(); i++) {
            if (treatments.get(i).getId().equals(treatment.getId())) {
                treatments.set(i, treatment);
                return;
            }
        }
    }

    @Override
    public void delete(String id) {
        treatments.removeIf(t -> t.getId().equals(id));
    }

    @Override
    public Treatment findById(String id) {
        return treatments.stream()
                .filter(t -> t.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<Treatment> findAll() {
        return new ArrayList<>(treatments);
    }

    @Override
    public List<Treatment> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }

        String lowerKeyword = keyword.toLowerCase().trim();
        return treatments.stream()
                .filter(t -> t.getName().toLowerCase().contains(lowerKeyword) ||
                            t.getCategory().toLowerCase().contains(lowerKeyword))
                .collect(Collectors.toList());
    }

    @Override
    public List<String> findAllCategories() {
        return treatments.stream()
                .map(Treatment::getCategory)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    @Override
    public List<Treatment> findByCategory(String category) {
        if (category == null || category.isEmpty()) {
            return findAll();
        }
        return treatments.stream()
                .filter(t -> t.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }
}
