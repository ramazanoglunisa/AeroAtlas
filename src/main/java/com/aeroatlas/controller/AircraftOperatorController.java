
package com.aeroatlas.controller;

import com.aeroatlas.entity.AircraftOperator;
import com.aeroatlas.service.AircraftOperatorService;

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
@RequestMapping("/api/aircraft-operators")
public class AircraftOperatorController {

    private final AircraftOperatorService service;

    public AircraftOperatorController(AircraftOperatorService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<AircraftOperator>> getAll() {
        return ResponseEntity.ok(service.getAllAircraftOperators());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AircraftOperator> getById(
            @PathVariable Integer id) {

        return service.getAircraftOperatorById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<AircraftOperator> create(
            @RequestBody AircraftOperator item) {

        AircraftOperator savedItem =
                service.saveAircraftOperator(item);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedItem);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AircraftOperator> update(
            @PathVariable Integer id,
            @RequestBody AircraftOperator item) {

        if (service.getAircraftOperatorById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        item.setAircraftOperatorId(id);

        return ResponseEntity.ok(
                service.saveAircraftOperator(item)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {

        if (service.getAircraftOperatorById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        service.deleteAircraftOperator(id);

        return ResponseEntity.noContent().build();
    }
}
