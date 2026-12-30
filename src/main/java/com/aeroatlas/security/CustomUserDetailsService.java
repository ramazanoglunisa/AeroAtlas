
package com.aeroatlas.security;

import com.aeroatlas.entity.AppUser;
import com.aeroatlas.repository.AppUserRepository;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final AppUserRepository appUserRepository;

    public CustomUserDetailsService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        if (email == null || email.isBlank()) {
            throw new UsernameNotFoundException("E-posta adresi boş bırakılamaz.");
        }

        AppUser appUser = appUserRepository
                .findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() ->
                        new UsernameNotFoundException("Kullanıcı bulunamadı.")
                );

        String passwordHash = appUser.getPasswordHash();

        if (passwordHash == null || passwordHash.isBlank()) {
            throw new UsernameNotFoundException("Kullanıcı şifre bilgisi geçersiz.");
        }

        String role = appUser.getRole();

        if (role == null || role.isBlank()) {
            role = "USER";
        }

        role = role.trim().toUpperCase(Locale.ROOT);

        if (!role.equals("ADMIN") && !role.equals("USER")) {
            throw new UsernameNotFoundException("Kullanıcı rolü geçersiz.");
        }

        return User.builder()
                .username(appUser.getEmail())
                .password(passwordHash)
                .roles(role)
                .disabled(!Boolean.TRUE.equals(appUser.getIsActive()))
                .build();
    }
}
