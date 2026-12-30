
package com.aeroatlas.controller;

import com.aeroatlas.service.AircraftFavoriteService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AircraftFavoriteController {

    private final AircraftFavoriteService favoriteService;

    public AircraftFavoriteController(
            AircraftFavoriteService favoriteService) {

        this.favoriteService = favoriteService;
    }

    @GetMapping("/favorites")
    public String favorites(
            Authentication authentication,
            Model model) {

        model.addAttribute(
                "favorites",
                favoriteService.getFavorites(authentication.getName())
        );

        return "favorites";
    }

    @PostMapping("/favorites/toggle/{aircraftId}")
    public String toggleFavorite(
            @PathVariable Integer aircraftId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            boolean added = favoriteService.toggleFavorite(
                    authentication.getName(),
                    aircraftId
            );

            if (added) {
                redirectAttributes.addFlashAttribute(
                        "successMessage",
                        "Uçak favorilerinize eklendi."
                );
            } else {
                redirectAttributes.addFlashAttribute(
                        "successMessage",
                        "Uçak favorilerinizden çıkarıldı."
                );
            }

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );
        }

        return "redirect:/aircraft/" + aircraftId;
    }
}
