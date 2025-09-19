package com.example.pfe2.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@PreAuthorize("hasRole('ROLE_REDACTEUR')")
@RequestMapping("/redacteur")  // Changer ici en /redacteur
public class RedacteurController {

    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        // Ajoute des données si nécessaire
        model.addAttribute("message", "Bienvenue sur votre tableau de bord, Rédacteur !");
        return "redacteur/dashboard";  // La vue redacteur/dashboard doit exister dans le dossier templates
    }
}
