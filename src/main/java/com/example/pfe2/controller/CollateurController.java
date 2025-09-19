package com.example.pfe2.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/collateur")
public class CollateurController {

    // Route pour le tableau de bord du Collateur
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Ajout d'attributs au modèle, si nécessaire
        model.addAttribute("message", "Bienvenue sur le tableau de bord du Collateur !");
        return "collateur/dashboard";  // Retourner la vue (template Thymeleaf)
    }


}
