
package com.aeroatlas.service;

import com.aeroatlas.entity.AppUser;
import com.aeroatlas.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class AppUserService {

    private final AppUserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public AppUserService(
            AppUserRepository repository,
            PasswordEncoder passwordEncoder) {

        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<AppUser> getAllUsers() {
        return repository.findAll();
    }

    public Optional<AppUser> getUserById(Integer id) {
        return repository.findById(id);
    }

    public Optional<AppUser> getUserByUsername(String username) {
        return repository.findByUsername(username);
    }

    public Optional<AppUser> getUserByEmail(String email) {
        return repository.findByEmail(email);
    }

    @Transactional
    public AppUser saveUser(AppUser user, String rawPassword) {

        if (user.getUsername() == null || user.getUsername().isBlank()) {
            throw new IllegalArgumentException("Kullanıcı adı boş bırakılamaz.");
        }

        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new IllegalArgumentException("E-posta boş bırakılamaz.");
        }

        if (user.getFullName() == null || user.getFullName().isBlank()) {
            throw new IllegalArgumentException("Ad soyad boş bırakılamaz.");
        }

        if (user.getRole() == null || user.getRole().isBlank()) {
            throw new IllegalArgumentException("Kullanıcı rolü boş bırakılamaz.");
        }

        String username = user.getUsername().trim();
        String email = user.getEmail().trim().toLowerCase(Locale.ROOT);
        String role = user.getRole().trim().toUpperCase(Locale.ROOT);

        if (!role.equals("ADMIN") && !role.equals("USER")) {
            throw new IllegalArgumentException("Geçersiz kullanıcı rolü.");
        }

        if (repository.findByUsername(username)
                .filter(existing -> !existing.getUserId().equals(user.getUserId()))
                .isPresent()) {
            throw new IllegalArgumentException("Bu kullanıcı adı zaten kullanılıyor.");
        }

        if (repository.findByEmail(email)
                .filter(existing -> !existing.getUserId().equals(user.getUserId()))
                .isPresent()) {
            throw new IllegalArgumentException("Bu e-posta adresi zaten kullanılıyor.");
        }

        AppUser savedUser;

        if (user.getUserId() != null) {
            savedUser = repository.findById(user.getUserId())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Kullanıcı bulunamadı."));
        } else {
            savedUser = new AppUser();
            savedUser.setCreatedAt(LocalDateTime.now());
        }

        savedUser.setUsername(username);
        savedUser.setEmail(email);
        savedUser.setFullName(user.getFullName().trim());
        savedUser.setRole(role);

        if (user.getIsActive() == null) {
            savedUser.setIsActive(true);
        } else {
            savedUser.setIsActive(user.getIsActive());
        }

        if (rawPassword != null && !rawPassword.isBlank()) {

            if (rawPassword.length() < 8) {
                throw new IllegalArgumentException(
                        "Şifre en az 8 karakter olmalıdır."
                );
            }

            savedUser.setPasswordHash(passwordEncoder.encode(rawPassword));

        } else if (user.getUserId() == null) {

            throw new IllegalArgumentException(
                    "Yeni kullanıcı için şifre zorunludur."
            );
        }

        return repository.save(savedUser);
    }

    @Transactional
    public void deleteUser(Integer id) {

        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("Kullanıcı bulunamadı.");
        }

        repository.deleteById(id);
    }
}
