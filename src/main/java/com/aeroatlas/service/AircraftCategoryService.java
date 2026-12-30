
package com.aeroatlas.service;

import com.aeroatlas.entity.AircraftCategory;
import com.aeroatlas.repository.AircraftCategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AircraftCategoryService {

    private final AircraftCategoryRepository repository;

    public AircraftCategoryService(AircraftCategoryRepository repository) {
        this.repository = repository;
    }

    public List<AircraftCategory> getAllCategories() {
        return repository.findAll();
    }

    public Optional<AircraftCategory> getCategoryById(Integer id) {
        return repository.findById(id);
    }

    public AircraftCategory saveCategory(AircraftCategory category) {
        return repository.save(category);
    }

    public void deleteCategory(Integer id) {
        repository.deleteById(id);
    }
}
