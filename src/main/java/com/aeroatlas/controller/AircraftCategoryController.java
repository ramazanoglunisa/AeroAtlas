
package com.aeroatlas.controller;

import com.aeroatlas.entity.AircraftCategory;
import com.aeroatlas.service.AircraftCategoryService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class AircraftCategoryController {

    private final AircraftCategoryService service;

    public AircraftCategoryController(AircraftCategoryService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<AircraftCategory>> getAll() {
        return ResponseEntity.ok(service.getAllCategories());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AircraftCategory> getById(
            @PathVariable Integer id) {

        return service.getCategoryById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<AircraftCategory> create(
            @RequestBody AircraftCategory category) {

        AircraftCategory savedCategory =
                service.saveCategory(category);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedCategory);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AircraftCategory> update(
            @PathVariable Integer id,
            @RequestBody AircraftCategory category) {

        if (service.getCategoryById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        category.setCategoryId(id);

        return ResponseEntity.ok(service.saveCategory(category));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {

        if (service.getCategoryById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        service.deleteCategory(id);

        return ResponseEntity.noContent().build();
    }
}
