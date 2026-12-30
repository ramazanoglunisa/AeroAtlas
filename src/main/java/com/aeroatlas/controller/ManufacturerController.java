
package com.aeroatlas.controller;

import com.aeroatlas.entity.Manufacturer;
import com.aeroatlas.service.ManufacturerService;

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
@RequestMapping("/api/manufacturers")
public class ManufacturerController {

    private final ManufacturerService service;

    public ManufacturerController(ManufacturerService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Manufacturer>> getAll() {
        return ResponseEntity.ok(service.getAllManufacturers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Manufacturer> getById(
            @PathVariable Integer id) {

        return service.getManufacturerById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Manufacturer> create(
            @RequestBody Manufacturer manufacturer) {

        Manufacturer savedManufacturer =
                service.saveManufacturer(manufacturer);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedManufacturer);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Manufacturer> update(
            @PathVariable Integer id,
            @RequestBody Manufacturer manufacturer) {

        if (service.getManufacturerById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        manufacturer.setManufacturerId(id);

        return ResponseEntity.ok(
                service.saveManufacturer(manufacturer)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {

        if (service.getManufacturerById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        service.deleteManufacturer(id);

        return ResponseEntity.noContent().build();
    }
}
