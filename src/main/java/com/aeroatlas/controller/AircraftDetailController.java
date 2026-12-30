
package com.aeroatlas.controller;

import com.aeroatlas.entity.Aircraft;
import com.aeroatlas.service.AircraftOperatorService;
import com.aeroatlas.service.AircraftService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class AircraftDetailController {

    private final AircraftService aircraftService;
    private final AircraftOperatorService aircraftOperatorService;

    public AircraftDetailController(
            AircraftService aircraftService,
            AircraftOperatorService aircraftOperatorService) {

        this.aircraftService = aircraftService;
        this.aircraftOperatorService = aircraftOperatorService;
    }

    @GetMapping("/aircraft/detail/{id}")
    public String showAircraftDetail(
            @PathVariable Integer id,
            Model model) {

        Aircraft aircraft = aircraftService.getAircraftById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Uçak kaydı bulunamadı."));

        model.addAttribute("aircraft", aircraft);

        model.addAttribute(
                "operatorAssignments",
                aircraftOperatorService.getAllAircraftOperators()
                        .stream()
                        .filter(item ->
                                item.getAircraft() != null
                                        && item.getAircraft()
                                        .getAircraftId()
                                        .equals(id))
                        .toList()
        );

        return "aircraft-detail";
    }
}
