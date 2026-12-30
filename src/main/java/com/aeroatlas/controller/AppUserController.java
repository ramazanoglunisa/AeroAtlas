
package com.aeroatlas.controller;

import com.aeroatlas.entity.AppUser;
import com.aeroatlas.service.AppUserService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class AppUserController {

    private final AppUserService service;

    public AppUserController(AppUserService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<AppUser>> getAll() {
        return ResponseEntity.ok(service.getAllUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppUser> getById(@PathVariable Integer id) {
        return service.getUserById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<AppUser> create(@RequestBody AppUser user) {

        String rawPassword = user.getPasswordHash();
        user.setPasswordHash(null);

        AppUser savedUser = service.saveUser(user, rawPassword);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedUser);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {

        if (service.getUserById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        service.deleteUser(id);

        return ResponseEntity.noContent().build();
    }
}
