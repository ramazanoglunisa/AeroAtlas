
package com.aeroatlas.controller;

import com.aeroatlas.entity.Aircraft;
import com.aeroatlas.service.AircraftService;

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
@RequestMapping("/api/aircraft")
public class AircraftController {

    private final AircraftService service;

    public AircraftController(AircraftService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Aircraft>> getAll() {
        return ResponseEntity.ok(service.getAllAircraft());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Aircraft> getById(@PathVariable Integer id) {
        return service.getAircraftById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Aircraft> create(@RequestBody Aircraft aircraft) {
        Aircraft savedAircraft = service.saveAircraft(aircraft);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedAircraft);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Aircraft> update(
            @PathVariable Integer id,
            @RequestBody Aircraft aircraft) {

        if (service.getAircraftById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        aircraft.setAircraftId(id);

        return ResponseEntity.ok(service.saveAircraft(aircraft));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {

        if (service.getAircraftById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        service.deleteAircraft(id);

        return ResponseEntity.noContent().build();
    }
}
