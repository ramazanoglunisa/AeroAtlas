
package com.aeroatlas.controller;

import com.aeroatlas.entity.Operator;
import com.aeroatlas.service.OperatorService;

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
@RequestMapping("/api/operators")
public class OperatorController {

    private final OperatorService service;

    public OperatorController(OperatorService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Operator>> getAll() {
        return ResponseEntity.ok(service.getAllOperators());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Operator> getById(@PathVariable Integer id) {
        return service.getOperatorById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Operator> create(
            @RequestBody Operator operator) {

        Operator savedOperator = service.saveOperator(operator);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedOperator);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Operator> update(
            @PathVariable Integer id,
            @RequestBody Operator operator) {

        if (service.getOperatorById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        operator.setOperatorId(id);

        return ResponseEntity.ok(service.saveOperator(operator));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {

        if (service.getOperatorById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        service.deleteOperator(id);

        return ResponseEntity.noContent().build();
    }
}
