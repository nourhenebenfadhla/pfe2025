package com.example.pfe2.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/directeur")
public class DirecteurController {

    @GetMapping("/dashboard")
    public String showDashboard() {
        return "directeur/dashboard"; // Chemin vers le fichier Thymeleaf dans resources/templates
    }
}
