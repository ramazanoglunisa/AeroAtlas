
package com.aeroatlas.controller;

import com.aeroatlas.entity.Aircraft;
import com.aeroatlas.repository.AircraftRepository;
import com.aeroatlas.repository.ManufacturerRepository;
import com.aeroatlas.repository.CountryRepository;
import com.aeroatlas.repository.AircraftCategoryRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class AuthController {

    private final AircraftRepository aircraftRepository;
    private final ManufacturerRepository manufacturerRepository;
    private final CountryRepository countryRepository;
    private final AircraftCategoryRepository categoryRepository;

    public AuthController(
            AircraftRepository aircraftRepository,
            ManufacturerRepository manufacturerRepository,
            CountryRepository countryRepository,
            AircraftCategoryRepository categoryRepository) {

        this.aircraftRepository = aircraftRepository;
        this.manufacturerRepository = manufacturerRepository;
        this.countryRepository = countryRepository;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String dashboard(
            Model model,
            Authentication authentication) {

        // Mevcut kayıt sayıları
        model.addAttribute(
                "totalAircraft",
                aircraftRepository.count()
        );

        model.addAttribute(
                "totalManufacturers",
                manufacturerRepository.count()
        );

        model.addAttribute(
                "totalCountries",
                countryRepository.count()
        );

        model.addAttribute(
                "totalCategories",
                categoryRepository.count()
        );

        // Uçak verileri
        List<Aircraft> aircraftList = aircraftRepository.findAll();

        // Ortalama azami hız
        double averageMaxSpeed = aircraftList.stream()
                .filter(a -> a.getMaxSpeed() != null)
                .mapToInt(Aircraft::getMaxSpeed)
                .average()
                .orElse(0.0);

        // Ortalama menzil
        double averageRange = aircraftList.stream()
                .filter(a -> a.getRangeKm() != null)
                .mapToInt(Aircraft::getRangeKm)
                .average()
                .orElse(0.0);

        model.addAttribute(
                "averageMaxSpeed",
                Math.round(averageMaxSpeed * 10.0) / 10.0
        );

        model.addAttribute(
                "averageRange",
                Math.round(averageRange * 10.0) / 10.0
        );

        // Kullanıcı rolü
        boolean isAdmin = authentication != null
                && authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                );

        model.addAttribute("isAdmin", isAdmin);

        return "dashboard";
    }
}
