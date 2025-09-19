package com.example.pfe2.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/super-verificateur")
public class SuperVerificateurController {

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Ajout d'attributs au modèle, si nécessaire
        model.addAttribute("message", "Bienvenue sur le tableau de bord SUPER-VERIFICATEUR !");
        return "super-verificateur/dashboard";  // Retourner la vue (template Thymeleaf)
    }
}
