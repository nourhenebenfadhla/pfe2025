package com.example.pfe2.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@PreAuthorize("hasRole('ROLE_RH')")
@RequestMapping("/rh")
public class RhController {

    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        // Ajoute des données si nécessaire
        return "rh/dashboard";  // La vue rh/dashboard doit exister dans le dossier templates
    }
}
