
package com.aeroatlas.controller;

import com.aeroatlas.entity.Aircraft;
import com.aeroatlas.entity.Manufacturer;
import com.aeroatlas.entity.AircraftCategory;
import com.aeroatlas.repository.ManufacturerRepository;
import com.aeroatlas.repository.AircraftCategoryRepository;
import com.aeroatlas.repository.AircraftOperatorRepository;
import com.aeroatlas.service.AircraftService;
import com.aeroatlas.service.ManufacturerService;
import com.aeroatlas.service.AircraftCategoryService;
import com.aeroatlas.service.AircraftFavoriteService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.aeroatlas.repository.AircraftSourceRepository;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Controller
public class AircraftPageController {

    private final AircraftService aircraftService;
    private final ManufacturerService manufacturerService;
    private final AircraftCategoryService categoryService;
    private final ManufacturerRepository manufacturerRepository;
    private final AircraftCategoryRepository categoryRepository;
    private final AircraftOperatorRepository aircraftOperatorRepository;
    private final AircraftSourceRepository aircraftSourceRepository;
    private final AircraftFavoriteService favoriteService;

    public AircraftPageController(
            AircraftService aircraftService,
            ManufacturerService manufacturerService,
            AircraftCategoryService categoryService,
            ManufacturerRepository manufacturerRepository,
            AircraftCategoryRepository categoryRepository,
            AircraftOperatorRepository aircraftOperatorRepository,
            AircraftSourceRepository aircraftSourceRepository,
            AircraftFavoriteService favoriteService) {

        this.aircraftService = aircraftService;
        this.manufacturerService = manufacturerService;
        this.categoryService = categoryService;
        this.manufacturerRepository = manufacturerRepository;
        this.categoryRepository = categoryRepository;
        this.aircraftOperatorRepository = aircraftOperatorRepository;
        this.aircraftSourceRepository = aircraftSourceRepository;
        this.favoriteService = favoriteService;

    }

    @GetMapping("/aircraft")
    public String aircraftList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer manufacturerId,
            @RequestParam(required = false) Integer categoryId,
            Model model,
            Authentication authentication) {

        List<Aircraft> aircraftList = aircraftService.getAllAircraft();

        if (keyword != null && !keyword.isBlank()) {
            String search = keyword.trim().toLowerCase(Locale.ROOT);

            aircraftList = aircraftList.stream()
                    .filter(a ->
                            (a.getModelName() != null
                                    && a.getModelName().toLowerCase(Locale.ROOT).contains(search))
                                    || (a.getManufacturer() != null
                                    && a.getManufacturer().getName() != null
                                    && a.getManufacturer().getName().toLowerCase(Locale.ROOT).contains(search))
                    )
                    .toList();
        }

        if (manufacturerId != null) {
            aircraftList = aircraftList.stream()
                    .filter(a -> a.getManufacturer() != null
                            && Objects.equals(
                            a.getManufacturer().getManufacturerId(),
                            manufacturerId
                    ))
                    .toList();
        }

        if (categoryId != null) {
            aircraftList = aircraftList.stream()
                    .filter(a -> a.getCategory() != null
                            && Objects.equals(
                            a.getCategory().getCategoryId(),
                            categoryId
                    ))
                    .toList();
        }

        boolean isAdmin = authentication != null
                && authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        model.addAttribute("aircraftList", aircraftList);
        model.addAttribute("manufacturers", manufacturerService.getAllManufacturers());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedManufacturerId", manufacturerId);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("isAdmin", isAdmin);

        return "aircraft";
    }

    @GetMapping("/aircraft/{id}")
    public String aircraftDetail(
            @PathVariable Integer id,
            Model model,
            Authentication authentication) {

        Aircraft aircraft = aircraftService.getAircraftById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Uçak bulunamadı."));

        model.addAttribute("aircraft", aircraft);

        model.addAttribute(
                "operatorAssignments",
                aircraftOperatorRepository.findByAircraft_AircraftId(id)
        );

        model.addAttribute(
                "sources",
                aircraftSourceRepository
                        .findByAircraft_AircraftIdOrderBySource_SourceId(id)
        );

        model.addAttribute(
                "isFavorite",
                favoriteService.isFavorite(authentication.getName(), id)
        );

        return "aircraft-detail";
    }

    @GetMapping("/admin/aircraft/new")
    public String newAircraftForm(Model model) {

        model.addAttribute("aircraft", new Aircraft());
        loadFormData(model);

        return "aircraft-form";
    }

    @PostMapping("/admin/aircraft/save")
    public String saveAircraft(
            @RequestParam(required = false) Integer aircraftId,
            @RequestParam(required = false) String modelName,
            @RequestParam(required = false) Integer manufacturerId,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) Short firstFlightYear,
            @RequestParam(required = false) Short productionStartYear,
            @RequestParam(required = false) Short productionEndYear,
            @RequestParam(required = false) Integer maxSpeed,
            @RequestParam(required = false) Integer rangeKm,
            @RequestParam(required = false) Integer serviceCeiling,
            @RequestParam(required = false) Short crewCount,
            @RequestParam(required = false) Integer capacity,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String imageUrl,
            Model model,
            RedirectAttributes redirectAttributes) {

        Aircraft aircraft = new Aircraft();

        try {
            if (aircraftId != null) {
                aircraft = aircraftService.getAircraftById(aircraftId)
                        .orElseThrow(() ->
                                new IllegalArgumentException("Uçak bulunamadı."));
            }

            if (modelName == null || modelName.isBlank()) {
                throw new IllegalArgumentException(
                        "Uçak modeli boş bırakılamaz."
                );
            }

            if (manufacturerId == null || categoryId == null) {
                throw new IllegalArgumentException(
                        "Lütfen üretici ve kategori seçin."
                );
            }

            if (imageUrl != null && imageUrl.length() > 1000) {
                throw new IllegalArgumentException(
                        "Görsel bağlantısı 1000 karakterden uzun olamaz."
                );
            }

            if (productionStartYear != null
                    && productionEndYear != null
                    && productionEndYear < productionStartYear) {
                throw new IllegalArgumentException(
                        "Üretim bitiş yılı, başlangıç yılından önce olamaz."
                );
            }

            Manufacturer manufacturer = manufacturerRepository
                    .findById(manufacturerId)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Üretici bulunamadı."));

            AircraftCategory category = categoryRepository
                    .findById(categoryId)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Kategori bulunamadı."));

            aircraft.setModelName(modelName.trim());
            aircraft.setManufacturer(manufacturer);
            aircraft.setCategory(category);
            aircraft.setFirstFlightYear(firstFlightYear);
            aircraft.setProductionStartYear(productionStartYear);
            aircraft.setProductionEndYear(productionEndYear);
            aircraft.setMaxSpeed(maxSpeed);
            aircraft.setRangeKm(rangeKm);
            aircraft.setServiceCeiling(serviceCeiling);
            aircraft.setCrewCount(crewCount);
            aircraft.setCapacity(capacity);
            aircraft.setDescription(description);
            aircraft.setImageUrl(imageUrl);

            aircraftService.saveAircraft(aircraft);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Uçak bilgileri başarıyla kaydedildi."
            );

            return "redirect:/aircraft";

        } catch (IllegalArgumentException e) {

            aircraft.setModelName(modelName);
            aircraft.setFirstFlightYear(firstFlightYear);
            aircraft.setProductionStartYear(productionStartYear);
            aircraft.setProductionEndYear(productionEndYear);
            aircraft.setMaxSpeed(maxSpeed);
            aircraft.setRangeKm(rangeKm);
            aircraft.setServiceCeiling(serviceCeiling);
            aircraft.setCrewCount(crewCount);
            aircraft.setCapacity(capacity);
            aircraft.setDescription(description);
            aircraft.setImageUrl(imageUrl);

            if (manufacturerId != null) {
                manufacturerRepository.findById(manufacturerId)
                        .ifPresent(aircraft::setManufacturer);
            }

            if (categoryId != null) {
                categoryRepository.findById(categoryId)
                        .ifPresent(aircraft::setCategory);
            }

            model.addAttribute("aircraft", aircraft);
            model.addAttribute("errorMessage", e.getMessage());
            loadFormData(model);

            return "aircraft-form";
        }
    }

    @GetMapping("/admin/aircraft/edit/{id}")
    public String editAircraft(
            @PathVariable Integer id,
            Model model) {

        Aircraft aircraft = aircraftService.getAircraftById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Uçak bulunamadı."));

        model.addAttribute("aircraft", aircraft);
        loadFormData(model);

        return "aircraft-form";
    }

    @PostMapping("/admin/aircraft/delete/{id}")
    public String deleteAircraft(
            @PathVariable Integer id,
            RedirectAttributes redirectAttributes) {

        if (aircraftService.getAircraftById(id).isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Silinmek istenen uçak bulunamadı."
            );

            return "redirect:/aircraft";
        }

        if (!aircraftOperatorRepository
                .findByAircraft_AircraftId(id).isEmpty()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Bu uçak bir veya daha fazla operatör ile eşleştirilmiştir. Önce uçak-operatör eşleştirmelerini kaldırmanız gerekir."
            );

            return "redirect:/aircraft";
        }

        try {
            aircraftService.deleteAircraft(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Uçak kaydı başarıyla silindi."
            );

        } catch (DataIntegrityViolationException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Uçak başka kayıtlarla ilişkili olduğu için silinemedi."
            );
        }

        return "redirect:/aircraft";
    }

    private void loadFormData(Model model) {

        model.addAttribute(
                "manufacturers",
                manufacturerService.getAllManufacturers()
        );

        model.addAttribute(
                "categories",
                categoryService.getAllCategories()
        );
    }
}
