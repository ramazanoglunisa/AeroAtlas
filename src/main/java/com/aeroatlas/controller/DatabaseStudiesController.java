package com.aeroatlas.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DatabaseStudiesController {

    @GetMapping("/database-studies")
    public String databaseStudies() {
        return "database-studies";
    }
}