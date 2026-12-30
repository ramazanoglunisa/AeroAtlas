
package com.aeroatlas.controller;

import com.aeroatlas.entity.Aircraft;
import com.aeroatlas.repository.AircraftRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

@Controller
public class AircraftComparisonController {

    private final AircraftRepository aircraftRepository;

    public AircraftComparisonController(
            AircraftRepository aircraftRepository) {
        this.aircraftRepository = aircraftRepository;
    }

    @GetMapping("/compare")
    public String compare(
            @RequestParam(required = false) Integer aircraft1Id,
            @RequestParam(required = false) Integer aircraft2Id,
            Model model) {

        // Veritabanındaki uçakları getir.
        List<Aircraft> aircraftList = aircraftRepository.findAll();

        model.addAttribute("aircraftList", aircraftList);

        // Seçilen ID değerlerini sayfada koru.
        model.addAttribute("selectedAircraft1Id", aircraft1Id);
        model.addAttribute("selectedAircraft2Id", aircraft2Id);

        // İki uçak da seçilmediyse yalnızca seçim ekranını göster.
        if (aircraft1Id == null && aircraft2Id == null) {
            return "aircraft-compare";
        }

        // İki uçak da seçilmelidir.
        if (aircraft1Id == null || aircraft2Id == null) {
            model.addAttribute(
                    "errorMessage",
                    "Karşılaştırma yapabilmek için iki uçak seçmelisiniz."
            );

            return "aircraft-compare";
        }

        // Aynı uçak iki kez seçilemez.
        if (aircraft1Id.equals(aircraft2Id)) {
            model.addAttribute(
                    "errorMessage",
                    "Lütfen karşılaştırmak için farklı iki uçak seçin."
            );

            return "aircraft-compare";
        }

        // Birinci uçağı bul.
        Optional<Aircraft> firstAircraft =
                aircraftRepository.findById(aircraft1Id);

        // İkinci uçağı bul.
        Optional<Aircraft> secondAircraft =
                aircraftRepository.findById(aircraft2Id);

        // Seçilen uçaklardan biri veritabanında bulunmuyorsa hata göster.
        if (firstAircraft.isEmpty() || secondAircraft.isEmpty()) {
            model.addAttribute(
                    "errorMessage",
                    "Seçilen uçaklardan biri bulunamadı. Lütfen tekrar seçim yapın."
            );

            return "aircraft-compare";
        }

        // Uçakları karşılaştırma sayfasına gönder.
        model.addAttribute("aircraft1", firstAircraft.get());
        model.addAttribute("aircraft2", secondAircraft.get());

        return "aircraft-compare";
    }
}
