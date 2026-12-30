
package com.aeroatlas.controller;

import com.aeroatlas.entity.Aircraft;
import com.aeroatlas.service.AircraftCategoryService;
import com.aeroatlas.service.AircraftService;
import com.aeroatlas.service.CountryService;
import com.aeroatlas.service.ManufacturerService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Locale;

@Controller
public class AircraftSearchController {

    private final AircraftService aircraftService;
    private final ManufacturerService manufacturerService;
    private final AircraftCategoryService categoryService;
    private final CountryService countryService;

    public AircraftSearchController(
            AircraftService aircraftService,
            ManufacturerService manufacturerService,
            AircraftCategoryService categoryService,
            CountryService countryService) {

        this.aircraftService = aircraftService;
        this.manufacturerService = manufacturerService;
        this.categoryService = categoryService;
        this.countryService = countryService;
    }

    @GetMapping("/aircraft/search")
    public String searchAircraft(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer manufacturerId,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) Integer countryId,
            @RequestParam(required = false) String aircraftType,
            @RequestParam(required = false) Integer minSpeed,
            @RequestParam(required = false) Integer maxSpeed,
            @RequestParam(required = false) Integer minRange,
            @RequestParam(required = false) Integer maxRange,
            Model model,
            Authentication auth) {

        // Arama kelimesini düzenle
        String searchTerm = keyword == null
                ? ""
                : keyword.trim().toLowerCase(Locale.ROOT);

        // Uçak türünü düzenle
        String selectedType = aircraftType == null
                ? ""
                : aircraftType.trim().toUpperCase(Locale.ROOT);

        // Geçersiz filtre değerlerini kontrol et
        String errorMessage = null;

        if ((minSpeed != null && minSpeed < 0)
                || (maxSpeed != null && maxSpeed < 0)
                || (minRange != null && minRange < 0)
                || (maxRange != null && maxRange < 0)) {

            errorMessage = "Hız ve menzil değerleri negatif olamaz.";

        } else if (minSpeed != null && maxSpeed != null
                && minSpeed > maxSpeed) {

            errorMessage = "Minimum hız, maksimum hızdan büyük olamaz.";

        } else if (minRange != null && maxRange != null
                && minRange > maxRange) {

            errorMessage = "Minimum menzil, maksimum menzilden büyük olamaz.";

        } else if (!selectedType.isEmpty()
                && !selectedType.equals("CIVIL")
                && !selectedType.equals("MILITARY")) {

            errorMessage = "Geçersiz uçak türü seçildi.";
        }

        // Filtreler geçerliyse arama yap
        List<Aircraft> filteredAircraft;

        if (errorMessage != null) {

            filteredAircraft = List.of();

        } else {

            filteredAircraft = aircraftService
                    .getAllAircraft()
                    .stream()

                    // Model veya üretici adına göre arama
                    .filter(aircraft ->
                            searchTerm.isEmpty()
                                    || (aircraft.getModelName() != null
                                    && aircraft.getModelName()
                                    .toLowerCase(Locale.ROOT)
                                    .contains(searchTerm))
                                    || (aircraft.getManufacturer() != null
                                    && aircraft.getManufacturer().getName() != null
                                    && aircraft.getManufacturer().getName()
                                    .toLowerCase(Locale.ROOT)
                                    .contains(searchTerm))
                    )

                    // Üretici filtresi
                    .filter(aircraft ->
                            manufacturerId == null
                                    || (aircraft.getManufacturer() != null
                                    && manufacturerId.equals(
                                    aircraft.getManufacturer()
                                            .getManufacturerId()))
                    )

                    // Kategori filtresi
                    .filter(aircraft ->
                            categoryId == null
                                    || (aircraft.getCategory() != null
                                    && categoryId.equals(
                                    aircraft.getCategory()
                                            .getCategoryId()))
                    )

                    // Üretici ülkesine göre filtreleme
                    .filter(aircraft ->
                            countryId == null
                                    || (aircraft.getManufacturer() != null
                                    && aircraft.getManufacturer().getCountry() != null
                                    && countryId.equals(
                                    aircraft.getManufacturer()
                                            .getCountry().getCountryId()))
                    )

                    // Sivil / askerî uçak filtresi
                    .filter(aircraft ->
                            selectedType.isEmpty()
                                    || (aircraft.getCategory() != null
                                    && aircraft.getCategory().getAircraftType() != null
                                    && selectedType.equalsIgnoreCase(
                                    aircraft.getCategory().getAircraftType()))
                    )

                    // Minimum hız
                    .filter(aircraft ->
                            minSpeed == null
                                    || (aircraft.getMaxSpeed() != null
                                    && aircraft.getMaxSpeed() >= minSpeed)
                    )

                    // Maksimum hız
                    .filter(aircraft ->
                            maxSpeed == null
                                    || (aircraft.getMaxSpeed() != null
                                    && aircraft.getMaxSpeed() <= maxSpeed)
                    )

                    // Minimum menzil
                    .filter(aircraft ->
                            minRange == null
                                    || (aircraft.getRangeKm() != null
                                    && aircraft.getRangeKm() >= minRange)
                    )

                    // Maksimum menzil
                    .filter(aircraft ->
                            maxRange == null
                                    || (aircraft.getRangeKm() != null
                                    && aircraft.getRangeKm() <= maxRange)
                    )

                    .toList();
        }

        // Filtrelenmiş uçak listesi
        model.addAttribute("aircraftList", filteredAircraft);

        // Dropdown verileri
        model.addAttribute(
                "manufacturers",
                manufacturerService.getAllManufacturers()
        );

        model.addAttribute(
                "categories",
                categoryService.getAllCategories()
        );

        model.addAttribute(
                "countries",
                countryService.getAllCountries()
        );

        // Kullanıcının seçtiği değerleri koru
        model.addAttribute("keyword", keyword == null ? "" : keyword);

        model.addAttribute(
                "selectedManufacturerId", manufacturerId);

        model.addAttribute(
                "selectedCategoryId", categoryId);

        model.addAttribute(
                "selectedCountryId", countryId);

        model.addAttribute(
                "selectedAircraftType", selectedType);

        model.addAttribute("minSpeed", minSpeed);
        model.addAttribute("maxSpeed", maxSpeed);
        model.addAttribute("minRange", minRange);
        model.addAttribute("maxRange", maxRange);

        model.addAttribute("searchPerformed", true);

        // Hata mesajı
        if (errorMessage != null) {
            model.addAttribute("errorMessage", errorMessage);
        }

        // Admin yetkisini koru
        boolean isAdmin = auth != null
                && auth.getAuthorities().stream()
                .anyMatch(x -> x.getAuthority().equals("ROLE_ADMIN"));

        model.addAttribute("isAdmin", isAdmin);

        return "aircraft";
    }
}
