
package com.aeroatlas.controller;

import com.aeroatlas.entity.Country;
import com.aeroatlas.service.CountryService;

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
@RequestMapping("/api/countries")
public class CountryController {

    private final CountryService service;

    public CountryController(CountryService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Country>> getAll() {
        return ResponseEntity.ok(service.getAllCountries());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Country> getById(@PathVariable Integer id) {
        return service.getCountryById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Country> create(@RequestBody Country country) {
        Country savedCountry = service.saveCountry(country);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedCountry);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Country> update(
            @PathVariable Integer id,
            @RequestBody Country country) {

        if (service.getCountryById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        country.setCountryId(id);

        return ResponseEntity.ok(service.saveCountry(country));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {

        if (service.getCountryById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        service.deleteCountry(id);

        return ResponseEntity.noContent().build();
    }
}
